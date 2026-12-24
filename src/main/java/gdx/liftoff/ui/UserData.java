/*
 * Copyright (c) 2026 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package gdx.liftoff.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class UserData {
    public static String projectName;
    public static String packageName;
    public static String mainClassName;
    public static ArrayList<String> platforms;
    public static LinkedHashSet<String> languages;
    public static LinkedHashMap<String, String> languageVersions;
    public static ArrayList<String> extensions;
    public static String template;
    public static LinkedHashSet<String> thirdPartyLibs;
    public static String libgdxVersion;
    public static String javaVersion;
    public static String appVersion;
    public static String gwtPluginVersion;
    public static boolean addGuiAssets;
    public static boolean addReadme;
    public static boolean requiresGL30;
    public static String gradleTasks;
    public static String projectPath;
    public static String androidPath;
    public static String log;

    public static ArrayList<String> getLanguages() {
        ArrayList<String> returnValue = new ArrayList<>();
        for (String language : languages) {
            returnValue.add(language + " " + languageVersions.get(language));
        }
        return returnValue;
    }
}
