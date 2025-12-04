/*
 * BaseUnitTest.java
 *
 * Copyright (c) 2016 Southwest Airlines, Co.
 * 2702 Love Field Drive, Dallas, TX 75235, U.S.A.
 * All rights reserved.
 *
 * This software is the confidential and proprietary information of
 * Southwest Airlines, Co.
 */
package com.swacorp.pdos.etl.library;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

//import org.junit.runner.RunWith;


/**
 * Base Unit Test
 *
 */
//@RunWith(MockitoJUnitRunner.class)
public abstract class BaseUnitTest {

   /**
    * Helper methods to load file content to String object
    *
    * @param fileName
    *           the file to load
    * @return the file as a string
    * @throws IOException
    */
   public static String loadFixture(final String fileName) throws IOException {
      InputStream is = BaseUnitTest.class.getResourceAsStream("/fixtures/" + fileName);
      BufferedInputStream bis = new BufferedInputStream(is);
      ByteArrayOutputStream buf = new ByteArrayOutputStream();
      try {
         int result = bis.read();
         while (result != -1) {
            byte b = (byte) result;
            buf.write(b);
            result = bis.read();
         }
      } finally {
         try {
            bis.close();
         } catch (IOException ex) {
            ex.printStackTrace();
         }
      }

      return buf.toString("UTF-8");
   }

   /**
    * Helper method to sleep for a certain amount of milliseconds. On interrupt, nothing will be
    * done.
    *
    * @param millis
    *           the long value of milliseconds to sleep.
    */
   public static void sleep(final long millis) {
      try {
         Thread.sleep(millis);
      } catch (InterruptedException e) {
         // Do nothing
      }
   }

}
