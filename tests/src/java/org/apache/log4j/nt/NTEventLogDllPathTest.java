/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.log4j.nt;

import java.io.File;
import java.io.IOException;

import junit.framework.TestCase;


/**
 * Tests resolution of the NTEventLogAppender DLL path configured through the
 * log4j.nteventlog.dll.path system property. Uses only NTEventLogDllPath, which
 * has no native static initializer, so it runs on any platform.
 */
public class NTEventLogDllPathTest extends TestCase {

  private String originalDllPath;

  public void setUp() {
    originalDllPath = System.getProperty(NTEventLogDllPath.DLL_PATH_PROPERTY);
    System.getProperties().remove(NTEventLogDllPath.DLL_PATH_PROPERTY);
  }

  public void tearDown() {
    if (originalDllPath != null) {
      System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, originalDllPath);
    } else {
      System.getProperties().remove(NTEventLogDllPath.DLL_PATH_PROPERTY);
    }
  }

  /**
   * When the system property is not set, resolveConfiguredDllPath should return null.
   */
  public void testResolveConfiguredDllPath_notSet() {
    System.getProperties().remove(NTEventLogDllPath.DLL_PATH_PROPERTY);
    assertNull(NTEventLogDllPath.resolveConfiguredDllPath());
  }

  /**
   * When the system property is an empty string, resolveConfiguredDllPath should return null.
   */
  public void testResolveConfiguredDllPath_emptyString() {
    System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, "");
    assertNull(NTEventLogDllPath.resolveConfiguredDllPath());
  }

  /**
   * When the system property is whitespace only, resolveConfiguredDllPath should return null.
   */
  public void testResolveConfiguredDllPath_whitespaceOnly() {
    System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, "   ");
    assertNull(NTEventLogDllPath.resolveConfiguredDllPath());
  }

  /**
   * When the system property is a relative path, resolveConfiguredDllPath should return null.
   */
  public void testResolveConfiguredDllPath_relativePath() {
    System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, "relative/path/NTEventLogAppender.dll");
    assertNull(NTEventLogDllPath.resolveConfiguredDllPath());
  }

  /**
   * A DLL planted in the current working directory and referenced through a
   * relative path must not be accepted: relative paths are resolved against the
   * working directory, which is exactly the DLL preloading vector.
   */
  public void testResolveConfiguredDllPath_relativePathToPlantedFile() throws IOException {
    File planted = new File("NTEventLogDllPathTest-planted.dll");
    planted.createNewFile();
    try {
      assertTrue(planted.exists());
      assertFalse(planted.isAbsolute());
      System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, planted.getPath());
      assertNull(NTEventLogDllPath.resolveConfiguredDllPath());
    } finally {
      planted.delete();
    }
  }

  /**
   * When the system property is an absolute path to a file that does not exist,
   * resolveConfiguredDllPath should return null.
   */
  public void testResolveConfiguredDllPath_absoluteButMissing() {
    String missingPath = new File(System.getProperty("java.io.tmpdir"), "no_such_NTEventLogAppender.dll")
        .getAbsolutePath();
    System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, missingPath);
    assertNull(NTEventLogDllPath.resolveConfiguredDllPath());
  }

  /**
   * When the system property is an absolute path to an existing file,
   * resolveConfiguredDllPath should return that absolute path.
   */
  public void testResolveConfiguredDllPath_absoluteAndExists() throws IOException {
    File tempFile = File.createTempFile("NTEventLogAppender", ".dll");
    tempFile.deleteOnExit();
    try {
      String absolutePath = tempFile.getAbsolutePath();
      System.setProperty(NTEventLogDllPath.DLL_PATH_PROPERTY, absolutePath);
      String result = NTEventLogDllPath.resolveConfiguredDllPath();
      assertNotNull(result);
      assertEquals(absolutePath, result);
    } finally {
      tempFile.delete();
    }
  }

  /**
   * NTEventLogAppender exposes the same property name as the helper.
   */
  public void testAppenderPropertyMatchesHelper() {
    assertEquals("log4j.nteventlog.dll.path", NTEventLogDllPath.DLL_PATH_PROPERTY);
    assertEquals(NTEventLogDllPath.DLL_PATH_PROPERTY, NTEventLogAppender.DLL_PATH_PROPERTY);
  }
}
