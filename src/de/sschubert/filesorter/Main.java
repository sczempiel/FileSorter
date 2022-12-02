package de.sschubert.filesorter;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;

public class Main {

	private static int totalFiles = 0;

	private static final BiConsumer<File, File> moveListener = (source, dest) -> {
		totalFiles++;
		if (totalFiles % 10 == 0) {
			System.out.print("\rCopied " + (totalFiles) + " files.");
		}
	};

	public static void main(String[] args) {

		boolean remove = false;
		boolean override = false;
		boolean groupImagesByResolution = false;
		boolean groupFilesByYearAndMonth = false;
		Integer filesPerDir = null;
		File targedDir = null;
		File sourceDir = null;
		Set<String> whiteList = null;
		Set<String> blackList = null;

		int i = 0;
		try {
			while (i < args.length) {
				String arg = args[i++];

				switch (arg) {
				case "-t":
					targedDir = new File(args[i++]);
					break;
				case "-s":
					sourceDir = new File(args[i++]);
					if (!sourceDir.exists()) {
						System.err.println("Source directory doesnt exist. Use -h for help.");
						System.exit(1);
					}
					break;
				case "-r":
					remove = true;
					break;
				case "-f":
					filesPerDir = Integer.valueOf(args[i++]);
					break;
				case "-o":
					override = true;
					break;
				case "-w":
					whiteList = new HashSet<>();
					for (String item : args[i++].split(",")) {
						whiteList.add(item.toUpperCase());
					}
					break;
				case "-b":
					blackList = new HashSet<>();
					for (String item : args[i++].split(",")) {
						blackList.add(item.toUpperCase());
					}
					break;
				case "-g":
					groupImagesByResolution = true;
					break;
				case "-d":
					groupFilesByYearAndMonth = true;
					break;
				case "-h":
					System.out.println("This programm copies all files in a given source path to a target directory.");
					System.out.println("It will sort all files by their file extension into different folders.");
					System.out.println("Following arguments are accepted.");
					System.out.println(
							"-t <PATH_TO_DIR> Path to the target directory. When it doesn't exist it will be created. (Requiered)");
					System.out.println("-s <PATH_TO_DIR> Path to the source directory. (Requiered)");
					System.out.println("-r If set the source file will be removed.");
					System.out.println(
							"-f <NUMBER> When given the Files will be grouped in sub folder with the given capacity. If the capacity is reached a new subfolder will be created.");
					System.out.println("-o When given, files will be overwritten in the target dir.");
					System.out.println(
							"-w \"<LIST_FILE_EXTENTIONS>\" A whitelist of (comma seperated) file extentions that should be copied. They will be interpreted case insensitive.");
					System.out.println(
							"-b \"<LIST_FILE_EXTENTIONS>\" A blacklist of (comma seperated) file extentions that should not be copied. They will be interpreted case insensitive. When both a whitelist and a blacklist is defined, the whitelist will be ignored.");
					System.out.println(
							"-g Groups images in resolution groups (16x16, 32x32, 64x64, 128x128, 256x256, 512x512, 1024x1024, bigger then 1024).");
					System.out.println("-d Groups files by year and month.");
					System.out.println("-h For help.");
					System.exit(1);
				default:
					System.err.println("Invalid argument: " + arg + ". Use -h for help.");
					System.exit(1);
				}
			}
		} catch (IndexOutOfBoundsException e) {
			System.err.println("Invalid number of arguments. Use -h for help.");
			System.exit(1);
		} catch (Exception e) {
			e.printStackTrace();
			System.exit(1);
		}

		if (whiteList != null && blackList != null) {
			whiteList = null;
		}
		System.out.println("Starting copying files in " + sourceDir + " to " + targedDir + ".");

		new FileMover(remove, groupImagesByResolution, groupFilesByYearAndMonth, override, filesPerDir, targedDir,
				sourceDir, whiteList, blackList, moveListener).move();
		System.out.println("");
		System.out.println("Finished..");
	}

}
