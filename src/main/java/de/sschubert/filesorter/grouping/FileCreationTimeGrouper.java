package de.sschubert.filesorter.grouping;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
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

	private static final Function<Instant, LocalDate> toLocalDate = i -> LocalDateTime
			.ofInstant(i, ZoneId.systemDefault()).toLocalDate();

	public static File getDestionation(File file, File target) throws IOException {
		Optional<LocalDate> maybeCreation = getCreationDate(file);

		if (maybeCreation.isEmpty()) {
			return new File(target, "unkown");
		}

		LocalDate creation = maybeCreation.get();

		File yearSubDestination = new File(target, String.valueOf(creation.getYear()));
		return new File(yearSubDestination, String.format("%02d", creation.getMonth().getValue()) + "-"
				+ String.valueOf(creation.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())));
	}

	private static Optional<LocalDate> getCreationDate(File file) throws IOException {
		BasicFileAttributes attributes = Files.readAttributes(file.toPath(), BasicFileAttributes.class);

		List<Optional<LocalDate>> creations = new ArrayList<>();

		creations.add(getCreationDateByMetaData(file));
		creations.add(getCreationByPattern1(file));
		creations.add(getCreationByPattern2(file));
		creations.add(getCreationDateByAttribute(attributes));
		creations.add(getLastModifiedDateByAttribute(attributes));

		return creations.stream().filter(Optional::isPresent).map(Optional::get)
				.reduce((l1, l2) -> l1.isBefore(l2) ? l1 : l2);
	}

	private static Optional<LocalDate> getCreationByPattern1(File file) {
		return getCreationByPattern(file, FILE_DATE_NAME_PATTERN_1);
	}

	private static Optional<LocalDate> getCreationByPattern2(File file) {
		return getCreationByPattern(file, FILE_DATE_NAME_PATTERN_2);
	}

	private static Optional<LocalDate> getCreationByPattern(File file, Pattern pattern) {
		String filename = file.getName();

		Matcher matcher = pattern.matcher(filename);

		if (matcher.matches()) {
			try {
				return Optional.of(LocalDate.parse(matcher.group(1), DateTimeFormatter.ofPattern("yyyyMMdd")));
			} catch (DateTimeException e) {
				// sometimes numbers are just numbers and not a date, so they should just be
				// ignored
			}
		}

		return Optional.empty();
	}

	private static Optional<LocalDate> getCreationDateByMetaData(File file) throws IOException {

		if (!FileHelper.isImage(file)) {
			return Optional.empty();
		}

		try {
			Metadata metadata = ImageMetadataReader.readMetadata(file);
			ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);

			return Optional.ofNullable(directory).map(d -> d.getDate(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL))
					.map(d -> d.toInstant()).map(toLocalDate);
		} catch (ImageProcessingException e) {
			// when the meta data can not be read it will just be ignored
		}

		return Optional.empty();
	}

	private static Optional<LocalDate> getCreationDateByAttribute(BasicFileAttributes attributes) throws IOException {
		return Optional.ofNullable(attributes.creationTime()).map(FileTime::toInstant).map(toLocalDate);
	}

	private static Optional<LocalDate> getLastModifiedDateByAttribute(BasicFileAttributes attributes) throws IOException {
		return Optional.ofNullable(attributes.lastModifiedTime()).map(FileTime::toInstant).map(toLocalDate);
	}

}
