/*
 *  Copyright (c) 2017 Tran Le Duy
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.duy.pascal;

import junit.framework.TestCase;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringResourceFormatTest extends TestCase {

    public void testUnConvertibleTypeExceptionTranslationsAcceptThreeArguments() throws IOException {
        File resDir = new File("src/main/res");
        if (!resDir.isDirectory()) {
            resDir = new File("app/src/main/res");
        }
        File[] valueDirs = resDir.listFiles();
        assertNotNull("resource directories", valueDirs);

        Pattern pattern = Pattern.compile(
                "<string name=\"UnConvertibleTypeException\">(.*?)</string>",
                Pattern.DOTALL);
        int checked = 0;
        for (File valueDir : valueDirs) {
            File msgError = new File(valueDir, "msg_error.xml");
            if (!msgError.isFile()) {
                continue;
            }
            String xml = readFile(msgError);
            Matcher matcher = pattern.matcher(xml);
            if (!matcher.find()) {
                continue;
            }
            String format = matcher.group(1);
            String message = String.format(Locale.ROOT, format, "value", "valueType", "targetType");
            assertTrue(valueDir.getName(), message.contains("valueType"));
            assertTrue(valueDir.getName(), message.contains("targetType"));
            checked++;
        }
        assertTrue("checked at least the default resource", checked > 0);
    }

    private static String readFile(File file) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream in = new FileInputStream(file);
        try {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
        } finally {
            in.close();
        }
        return new String(out.toByteArray(), "UTF-8");
    }
}
