package de.sschubert.filesorter;

import java.io.File;
import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import javax.imageio.stream.ImageInputStream;

public class FileMover {

	private static final Pattern FILE_DATE_NAME_PATTERN_1 = Pattern.compile("^.*?\\D?(\\d{8})(\\D|$).*$");
	private static final Pattern FILE_DATE_NAME_PATTERN_2 = Pattern.compile("^.*?\\D?(\\d{4}-\\d{2}-\\{2})(\\D|$).*$");

	private final boolean remove;
	private final boolean groupImagesByResolution;
	private final boolean groupFilesByYearAndMonth;
	private final CopyOption[] options;
	private final Integer filesPerDir;
	private final File targedDir;
	private final File sourceDir;
	private final Set<String> whiteList;
	private final Set<String> blackList;
	// BiConsumer<source, destination>
	private final BiConsumer<File, File> onMoveListener;

	private final Map<String, Integer> countPerFileExtention = new HashMap<>();
	private final Map<String, Integer> endRangePerFileExtention = new HashMap<>();

	public FileMover(boolean remove, boolean groupImagesByResolution, boolean groupFilesByYearAndMonth,
			boolean override, Integer filesPerDir, File targedDir, File sourceDir, Set<String> whiteList,
			Set<String> blackList) {
		this(remove, groupImagesByResolution, groupFilesByYearAndMonth, override, filesPerDir, targedDir, sourceDir,
				whiteList, blackList, null);
	}

	public FileMover(boolean remove, boolean groupImagesByResolution, boolean groupFilesByYearAndMonth,
			boolean override, Integer filesPerDir, File targedDir, File sourceDir, Set<String> whiteList,
			Set<String> blackList, BiConsumer<File, File> onMoveListener) {
		this.groupImagesByResolution = groupImagesByResolution;
		this.remove = remove;
		this.filesPerDir = filesPerDir;
		this.targedDir = targedDir;
		this.sourceDir = sourceDir;
		this.whiteList = whiteList;
		this.blackList = blackList;
		this.onMoveListener = onMoveListener;
		this.groupFilesByYearAndMonth = groupFilesByYearAndMonth;

		if (override) {
			this.options = new CopyOption[1];
			this.options[0] = StandardCopyOption.REPLACE_EXISTING;
		} else {
			this.options = new CopyOption[0];
		}
	}

	public void move() {
		this.move(this.sourceDir);
	}

	private void move(File source) {
		if (!source.exists() || !source.canRead()) {
			return;
		}

		if (source.isDirectory()) {
			for (File child : source.listFiles()) {
				this.move(child);
			}
		} else {
			this.copy(source);
		}
	}

	private void copy(File source) {
		try {
			String extension = this.getFileExtension(source);

			if (this.whiteList != null || this.blackList != null) {
				if (extension == null) {
					return;
				}
				String uppedExtension = extension.toUpperCase();

				if (this.blackList != null && this.blackList.contains(uppedExtension)) {
					return;
				}

				if (this.whiteList != null && !this.whiteList.contains(uppedExtension)) {
					return;
				}
			}

			File destination = this.getFileDestination(source, extension);

			if (!destination.exists()) {
				destination.mkdirs();
			}

			destination = new File(destination, source.getName());

			if (this.remove) {
				Files.move(source.toPath(), destination.toPath(), this.options);
			} else {
				Files.copy(source.toPath(), destination.toPath(), this.options);
			}

			if (this.onMoveListener != null) {
				this.onMoveListener.accept(source, destination);
			}
		} catch (FileAlreadyExistsException e) {
			// nothing to do here
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private File getFileDestination(File source, String extension) {
		if (extension == null) {
			extension = "other";
		}

		File destination = new File(this.targedDir, extension);

		try {
			if (this.groupImagesByResolution) {
				String mimetype = Files.probeContentType(source.toPath());

				if (mimetype.startsWith("image")) {
					int maxResolution = this.getMaxResolution(source, extension);
					if (maxResolution <= 16) {
						destination = new File(destination, "16x16");
					} else if (maxResolution <= 32) {
						destination = new File(destination, "32x32");
					} else if (maxResolution <= 64) {
						destination = new File(destination, "64x64");
					} else if (maxResolution <= 128) {
						destination = new File(destination, "128x128");
					} else if (maxResolution <= 256) {
						destination = new File(destination, "256x256");
					} else if (maxResolution <= 512) {
						destination = new File(destination, "512x512");
					} else if (maxResolution <= 1024) {
						destination = new File(destination, "1024x1024");
					} else {
						destination = new File(destination, "bigger then 1024");
					}

				}

			} else if (this.groupFilesByYearAndMonth) {
				LocalDate creation = this.getCreationDate(source);

				destination = new File(destination, String.valueOf(creation.getYear()));
				destination = new File(destination, String.format("%02d", creation.getMonth().getValue()) + "-"
						+ String.valueOf(creation.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())));
			}
		} catch (IOException e) {
			destination = new File(destination, "unknown");
		}

		if (this.filesPerDir != null) {
			String path = destination.getAbsolutePath();
			Integer count = this.countPerFileExtention.get(path);

			if (count == null) {
				count = 0;
				this.endRangePerFileExtention.put(path, this.filesPerDir);
			}

			int endRange = this.endRangePerFileExtention.get(path);

			if (endRange == count) {
				endRange += this.filesPerDir;
				this.endRangePerFileExtention.put(path, endRange);
			}

			int startRange = endRange - this.filesPerDir + 1;

			count++;

			this.countPerFileExtention.put(path, count);

			destination = new File(destination, startRange + "-" + endRange);

		}

		return destination;
	}

	private String getFileExtension(File file) {
		String[] splitted = file.getName().split("\\.");

		if (splitted.length > 1) {
			return splitted[splitted.length - 1];
		} else {
			return null;
		}
	}

	/**
	 * Gets image dimensions for given file
	 * 
	 * @param imgFile image file
	 * @return dimensions of image
	 * @throws IOException if the file is not a known image
	 */
	public int getMaxResolution(File image, String extension) throws IOException {
		Iterator<ImageReader> iter = ImageIO.getImageReadersBySuffix(extension);
		while (iter.hasNext()) {
			ImageReader reader = iter.next();
			try {
				ImageInputStream stream = new FileImageInputStream(image);
				reader.setInput(stream);
				int width = reader.getWidth(reader.getMinIndex());
				int height = reader.getHeight(reader.getMinIndex());

				if (width > height) {
					return width;
				}
				return height;
			} finally {
				reader.dispose();
			}
		}

		throw new IOException("Not a known image file: " + image.getAbsolutePath());
	}

	public LocalDate getCreationDate(File file) throws IOException {

		String filename = file.getName();

		Matcher matcher = FILE_DATE_NAME_PATTERN_1.matcher(filename);

		if (matcher.matches()) {
			return LocalDate.parse(matcher.group(1), DateTimeFormatter.ofPattern("yyyyMMdd"));
		}

		matcher = FILE_DATE_NAME_PATTERN_2.matcher(filename);

		if (matcher.matches()) {
			return LocalDate.parse(matcher.group(1), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		}

		FileTime creationTime = (FileTime) Files.getAttribute(file.toPath(), "creationTime");

		return LocalDateTime.ofInstant(creationTime.toInstant(), ZoneId.systemDefault()).toLocalDate();

	}
}
