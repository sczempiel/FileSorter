package de.sschubert.filesorter;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MoveRunData {
	private final File baseTargetDir;

	private final boolean remove;
	private final boolean override;

	private final Set<String> whiteList;
	private final Set<String> blackList;

	private final boolean groupImagesByResolution;
	private final boolean groupFilesByYearAndMonth;
	private final boolean groupByExtension;
	private final Integer filesPerDir;

	private final Map<String, Integer> countPerFolder = new HashMap<>();
	private final Map<String, Integer> endRangePerFolder = new HashMap<>();

	public MoveRunData(File baseTargetDir , boolean remove, boolean override, Set<String> whiteList,
			Set<String> blackList, boolean groupImagesByResolution, boolean groupFilesByYearAndMonth,
			boolean groupByExtension, Integer filesPerDir) {
		this.baseTargetDir = baseTargetDir;
		this.remove = remove;
		this.override = override;
		this.whiteList = whiteList;
		this.blackList = blackList;
		this.groupImagesByResolution = groupImagesByResolution;
		this.groupFilesByYearAndMonth = groupFilesByYearAndMonth;
		this.groupByExtension = groupByExtension;
		this.filesPerDir = filesPerDir;
	}

	public File getBaseTargetDir() {
		return baseTargetDir;
	}

	public boolean isRemove() {
		return remove;
	}

	public boolean isOverride() {
		return override;
	}

	public Set<String> getWhiteList() {
		return whiteList;
	}

	public Set<String> getBlackList() {
		return blackList;
	}

	public boolean isGroupImagesByResolution() {
		return groupImagesByResolution;
	}

	public boolean isGroupFilesByYearAndMonth() {
		return groupFilesByYearAndMonth;
	}

	public boolean isGroupByExtension() {
		return groupByExtension;
	}

	public Integer getFilesPerDir() {
		return filesPerDir;
	}

	public Map<String, Integer> getCountPerFolder() {
		return countPerFolder;
	}

	public Map<String, Integer> getEndRangePerFolder() {
		return endRangePerFolder;
	}
}
