package de.sschubert.filesorter.grouping;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;

import de.sschubert.filesorter.FileHelper;

public class FileCreationTimeGrouper {

	private static final Pattern FILE_DATE_NAME_PATTERN_1 = Pattern.compile("^.*?\\D?(\\d{8})(\\D|$).*$");
	private static final Pattern FILE_DATE_NAME_PATTERN_2 = Pattern.compile("^.*?\\D?(\\d{4}-\\d{2}-\\{2})(\\D|$).*$");

	public static File getDestionation(File file, File target) throws IOException {
		LocalDate creation = getCreationDate(file);

		File yearSubDestination = new File(target, String.valueOf(creation.getYear()));
		return new File(yearSubDestination, String.format("%02d", creation.getMonth().getValue()) + "-"
				+ String.valueOf(creation.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())));
	}

	private static LocalDate getCreationDate(File file) throws IOException {
		String filename = file.getName();

		Matcher matcher = FILE_DATE_NAME_PATTERN_1.matcher(filename);

		if (matcher.matches()) {
			return LocalDate.parse(matcher.group(1), DateTimeFormatter.ofPattern("yyyyMMdd"));
		}

		matcher = FILE_DATE_NAME_PATTERN_2.matcher(filename);

		if (matcher.matches()) {
			return LocalDate.parse(matcher.group(1), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		}

		Instant creationTime = null;
		
		if (FileHelper.isImage(file)) {
			try {
				Metadata metadata = ImageMetadataReader.readMetadata(file);
				ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);

				creationTime = directory.getDate(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL).toInstant();
			} catch (ImageProcessingException e) {
				// when the meta data can not be read it will just be ignored
			}
		}

		if (creationTime == null) {
			creationTime = ((FileTime) Files.getAttribute(file.toPath(), "creationTime")).toInstant();
		}

		return LocalDateTime.ofInstant(creationTime, ZoneId.systemDefault()).toLocalDate();
	}
}
