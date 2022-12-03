package de.sschubert.filesorter;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;

import org.junit.jupiter.api.Test;

import de.sschubert.filesorter.grouping.FileCreationTimeGrouper;

public class FileCreationTimeGrouperTest {

	@Test
	public void test() throws Exception {
		File file = new File(FileCreationTimeGrouperTest.class.getClassLoader().getResource("2012-11-21_14.20.44.jpg").getPath());
		
		File result = FileCreationTimeGrouper.getDestionation(file, file.getParentFile());
		assertNotNull(result);
	}
	
}
