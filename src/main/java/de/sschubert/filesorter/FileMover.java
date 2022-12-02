package de.sschubert.filesorter;

import java.io.File;
import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public class FileMover {

	private final FileDestinationCalculator destinationCalculator;
	private final MoveRunData data;
	private final CopyOption[] options;
	private final BiConsumer<File, File> onMoveListener;

	public static FileMover with(MoveRunData data, BiConsumer<File, File> onMoveListener) {
		return new FileMover(data, onMoveListener);
	}
	
	private FileMover(MoveRunData data, BiConsumer<File, File> onMoveListener) {
		this.data = data;
		this.onMoveListener = onMoveListener;
		
		destinationCalculator = FileDestinationCalculator.with(data);

		if (data.isOverride()) {
			this.options = new CopyOption[1];
			this.options[0] = StandardCopyOption.REPLACE_EXISTING;
		} else {
			this.options = new CopyOption[0];
		}
	}

	public void move(File source) {
		if (source == null || !source.exists() || !source.canRead()) {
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
			String extension = FileHelper.getFileExtension(source);

			if (this.data.getWhiteList() != null || this.data.getBlackList() != null) {
				if (extension == null) {
					return;
				}
				String uppedExtension = extension.toUpperCase();

				if (data.getBlackList() != null && data.getBlackList().contains(uppedExtension)) {
					return;
				}

				if (this.data.getWhiteList() != null && !this.data.getWhiteList().contains(uppedExtension)) {
					return;
				}
			}

			File folder = destinationCalculator.getFileDestination(source);

			if (!folder.exists()) {
				folder.mkdirs();
			}

			String newFileName = source.getName();
			File destination = new File(folder, newFileName);

			if (!data.isOverride()) {
				int count = 1;
				while (destination.exists()) {
					String[] fileName = newFileName.split("\\.");
					fileName[0] = fileName[0] + " (" + count + ")";

					newFileName = Arrays.stream(fileName).collect(Collectors.joining("."));
					destination = new File(folder, newFileName);
				}
			}

			if (this.data.isRemove()) {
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

}
