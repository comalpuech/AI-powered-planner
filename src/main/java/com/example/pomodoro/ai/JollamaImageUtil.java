/*
This code was based on Jollama https://github.com/aholinch/jollama/tree/main
and modified by Alessandro Soro (QUT) to use in CAB302

MIT License

Copyright (c) jollama

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
 */

package com.example.pomodoro.ai;

import java.io.File;
import java.io.FileInputStream;
import java.util.Base64;

/**
 * Utility class for converting image files to Base64 strings.
 * Used to encode images for LLM-based visual processing tasks.
 */
public class JollamaImageUtil {

    /**
     * Converts a file path to a Base64-encoded string.
     *
     * @param imageFile The path of the image file.
     * @return The Base64 string of the file's binary data.
     */
    public static String imageToBase64(String imageFile) {
        File f = new File(imageFile);
        return imageToBase64(f);
    }

    /**
     * Converts a File object to a Base64-encoded string.
     *
     * @param imageFile The File object representing the image.
     * @return A Base64-encoded string of the file's content.
     */
    public static String imageToBase64(File imageFile) {
        int size = (int) imageFile.length();
        byte[] ba = new byte[size];

        FileInputStream fis = null;
        try {
            fis = new FileInputStream(imageFile);
            byte[] small = new byte[4096];
            int numRead;
            int tot = 0;
            numRead = fis.read(small);
            while (numRead > 0) {
                System.arraycopy(small, 0, ba, tot, numRead);
                tot += numRead;
                numRead = fis.read(small);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (Exception ex) {
                    // ignored
                }
            }
        }
        return bytesToBase64(ba);
    }

    /**
     * Encodes a byte array into a Base64 string.
     *
     * @param ba Byte array to encode.
     * @return Base64-encoded representation of the byte array.
     */
    public static String bytesToBase64(byte[] ba) {
        return Base64.getEncoder().encodeToString(ba);
    }
}
