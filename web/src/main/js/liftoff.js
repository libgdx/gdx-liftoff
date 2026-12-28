import {zipSync} from "https://cdn.jsdelivr.net/npm/fflate@0.8.2/esm/browser.js";
import * as core from "./liftoff-core.js";

const EMPTY_BYTES = new Uint8Array(0);

let cachedRawCatalog = null;
let cachedDefaults = null;
let cachedCatalog = null;

function getDefaultBaseUrl() {
    return typeof import.meta !== "undefined" && import.meta.url
        ? new URL("./", import.meta.url).href
        : "./";
}

function getRawCatalog() {
    if (!cachedRawCatalog) {
        cachedRawCatalog = core.getCatalog();
    }
    return cachedRawCatalog;
}

function getDefaults() {
    if (!cachedDefaults) {
        const raw = getRawCatalog().defaults;
        const keys = Array.from(raw.languageVersionKeys ?? []);
        const values = Array.from(raw.languageVersionValues ?? []);
        const languageVersions = {};
        const count = Math.min(keys.length, values.length);
        for (let i = 0; i < count; i++) {
            languageVersions[keys[i]] = values[i];
        }
        cachedDefaults = {
            name: raw.name,
            rootPackage: raw.rootPackage,
            mainClass: raw.mainClass,
            androidSdk: raw.androidSdk,
            platforms: Array.from(raw.platforms),
            languages: Array.from(raw.languages),
            languageVersions,
            officialExtensions: Array.from(raw.officialExtensions),
            thirdPartyExtensions: Array.from(raw.thirdPartyExtensions),
            template: raw.template,
            version: raw.version,
            gdxVersion: raw.gdxVersion,
            javaVersion: raw.javaVersion,
            gwtPluginVersion: raw.gwtPluginVersion,
            serverJavaVersion: raw.serverJavaVersion,
            desktopJavaVersion: raw.desktopJavaVersion,
            generateSkin: Boolean(raw.generateSkin),
            generateReadme: Boolean(raw.generateReadme),
            generateEditorConfig: Boolean(raw.generateEditorConfig),
            indentSize: Number(raw.indentSize),
            requiresGL30: Boolean(raw.requiresGL30),
            includeGradleWrapper: Boolean(raw.includeGradleWrapper),
            gradleTasks: Array.from(raw.gradleTasks),
        };
    }
    return cachedDefaults;
}

function unescapePropertyValue(raw) {
    return raw.replace(/\\([nrt\\])/g, (_match, ch) => {
        switch (ch) {
            case "n":
                return "\n";
            case "r":
                return "\r";
            case "t":
                return "\t";
            default:
                return ch;
        }
    });
}

function parseProperties(text) {
    const props = {};
    for (const rawLine of text.split(/\r?\n/)) {
        const line = rawLine.trimStart();
        if (!line || line.startsWith("#") || line.startsWith("!")) {
            continue;
        }
        const eqIndex = line.indexOf("=");
        const colonIndex = line.indexOf(":");
        let sepIndex = -1;
        if (eqIndex !== -1 && colonIndex !== -1) {
            sepIndex = Math.min(eqIndex, colonIndex);
        } else {
            sepIndex = Math.max(eqIndex, colonIndex);
        }
        if (sepIndex === -1) continue;
        const key = line.slice(0, sepIndex).trim();
        if (!key) continue;
        const value = unescapePropertyValue(line.slice(sepIndex + 1).trimStart());
        props[key] = value;
    }
    return props;
}

function parseKeywords(raw) {
    if (!raw) return [];
    return raw
        .split(",")
        .map((term) => term.trim())
        .filter(Boolean);
}

function sortKeyForLibrary(label) {
    return label.replace(/^gdx[ -]?/i, "").toLowerCase();
}

async function loadNlsProperties(options = {}) {
    try {
        const fetcher =
            options.fetchResource ?? createDefaultFetcher(options.baseUrl ?? getDefaultBaseUrl());
        const bytes = await fetcher("ui-data/nls.properties");
        const text = new TextDecoder("utf-8").decode(bytes);
        return parseProperties(text);
    } catch (err) {
        console.warn("Failed to load ui-data/nls.properties; falling back to default labels.", err);
        return {};
    }
}

/**
 * Returns the Liftoff catalog enriched with labels, descriptions, and search keywords
 * from `ui-data/nls.properties`.
 */
export async function getCatalog(options = {}) {
    const hasCustomLoader = Boolean(options.fetchResource || options.baseUrl);
    if (cachedCatalog && !hasCustomLoader) {
        return cachedCatalog;
    }

    const raw = getRawCatalog();
    const nls = await loadNlsProperties(options);

    const platforms = Array.from(raw.platforms, (p) => ({
        id: p.id,
        label: nls[p.id] || p.label,
        description: nls[`${p.id}Tip`] || p.description,
        order: p.order,
        isStandard: Boolean(p.isStandard),
        required: Boolean(p.required),
    }));

    const languages = Array.from(raw.languages, (lang) => ({
        id: lang.id,
        label: nls[lang.id] || lang.label,
        description: nls[`${lang.id}Tip`] || lang.description,
        version: lang.version,
        url: nls[`${lang.id}Url`] || "",
    }));

    const mapLibrary = (lib) => ({
        id: lib.id,
        label: nls[lib.id] || lib.label,
        description: nls[`${lib.id}Tip`] || lib.description,
        name: lib.name,
        group: lib.group,
        version: lib.version,
        url: lib.url || nls[`${lib.id}Url`] || "",
        official: Boolean(lib.official),
        keywords: parseKeywords(nls[`${lib.id}Terms`]),
    });

    const officialExtensions = Array.from(raw.officialExtensions, mapLibrary);
    const thirdPartyExtensions = Array.from(raw.thirdPartyExtensions, mapLibrary).sort((a, b) =>
        sortKeyForLibrary(a.label).localeCompare(sortKeyForLibrary(b.label), undefined, {
            numeric: true,
            sensitivity: "base",
        }),
    );

    const templates = Array.from(raw.templates, (tmpl) => ({
        id: tmpl.id,
        label: nls[tmpl.id] || tmpl.label,
        description: nls[`${tmpl.id}Tip`] || tmpl.description,
    }));

    const catalog = {
        defaults: getDefaults(),
        platforms,
        languages,
        officialExtensions,
        thirdPartyExtensions,
        templates,
    };

    if (!hasCustomLoader) {
        cachedCatalog = catalog;
    }
    return catalog;
}

export function isValidProjectName(input) {
    return core.isValidProjectName(input ?? "");
}

export function isValidPackageName(input) {
    return core.isValidPackageName(input ?? "");
}

export function isValidClassName(input) {
    return core.isValidClassName(input ?? "");
}

/**
 * Validates the core fields of a project configuration.
 * Returns { valid: boolean, errors: { name?: string, rootPackage?: string, mainClass?: string, javaVersion?: string } }.
 */
export function validateConfig(config = {}) {
    const defaults = getDefaults();
    const name = config.name ?? defaults.name;
    const rootPackage = config.rootPackage ?? defaults.rootPackage;
    const mainClass = config.mainClass ?? defaults.mainClass;
    const platforms = Array.isArray(config.platforms) ? config.platforms : defaults.platforms;
    const javaVersion = String(config.javaVersion ?? defaults.javaVersion).trim();

    const errors = {};
    if (!name) {
        errors.name = "Project name cannot be empty.";
    } else if (!isValidProjectName(name)) {
        errors.name =
            "Project name must contain at least one alphanumeric character and cannot contain a colon (:).";
    }

    if (!rootPackage) {
        errors.rootPackage = "Package name cannot be empty.";
    } else if (!isValidPackageName(rootPackage)) {
        errors.rootPackage = "Package name is not a valid Java package, or lacks a dot (.).";
    }

    if (!mainClass) {
        errors.mainClass = "Main class name cannot be empty.";
    } else if (!isValidClassName(mainClass)) {
        errors.mainClass = "Main class name is not a valid Java identifier.";
    }

    if (platforms.includes("html")) {
        const parsedJava = Number(javaVersion);
        if (!Number.isFinite(parsedJava) || parsedJava > 11) {
            errors.javaVersion = "Java target must be 11 or lower for HTML (GWT) compatibility.";
        }
    }

    return {
        valid: Object.keys(errors).length === 0,
        errors,
    };
}

function normalizeConfig(input = {}) {
    const d = getDefaults();
    const javaVersion = String(input.javaVersion ?? d.javaVersion);
    const langVersions = {...d.languageVersions, ...(input.languageVersions ?? {})};
    const languageVersionKeys = Object.keys(langVersions);
    const languageVersionValues = languageVersionKeys.map((k) => String(langVersions[k]));

    const platforms = Array.isArray(input.platforms) ? [...input.platforms] : [...d.platforms];
    if (!platforms.includes("core")) {
        platforms.unshift("core");
    }

    return {
        name: String(input.name ?? d.name),
        rootPackage: String(input.rootPackage ?? d.rootPackage),
        mainClass: String(input.mainClass ?? d.mainClass),
        androidSdk: String(input.androidSdk ?? d.androidSdk),
        platforms,
        languages: Array.isArray(input.languages) ? [...input.languages] : [...d.languages],
        languageVersionKeys,
        languageVersionValues,
        officialExtensions: Array.isArray(input.officialExtensions)
            ? [...input.officialExtensions]
            : [...d.officialExtensions],
        thirdPartyExtensions: Array.isArray(input.thirdPartyExtensions)
            ? [...input.thirdPartyExtensions]
            : [...d.thirdPartyExtensions],
        template: String(input.template ?? d.template),
        version: String(input.version ?? d.version),
        gdxVersion: String(input.gdxVersion ?? d.gdxVersion),
        javaVersion,
        gwtPluginVersion: String(input.gwtPluginVersion ?? d.gwtPluginVersion),
        serverJavaVersion: String(input.serverJavaVersion ?? javaVersion),
        desktopJavaVersion: String(input.desktopJavaVersion ?? javaVersion),
        generateSkin: Boolean(input.generateSkin ?? d.generateSkin),
        generateReadme: Boolean(input.generateReadme ?? d.generateReadme),
        generateEditorConfig: Boolean(input.generateEditorConfig ?? d.generateEditorConfig),
        indentSize: Number(input.indentSize ?? d.indentSize),
        requiresGL30: Boolean(input.requiresGL30 ?? d.requiresGL30),
        includeGradleWrapper: Boolean(input.includeGradleWrapper ?? d.includeGradleWrapper),
        gradleTasks: Array.isArray(input.gradleTasks) ? [...input.gradleTasks] : [...d.gradleTasks],
    };
}

function normalizePath(rawPath) {
    return rawPath.replace(/^\/+|\/+$/g, "").replace(/\/+/g, "/");
}

function toWebResourcePath(resourcePath) {
    // the dot handling hack is for the built-in IntelliJ web server
    return resourcePath
        .replace(/^\/+/, "")
        .split("/")
        .map((segment) => (segment.startsWith(".") ? `_dot_${segment.slice(1)}` : segment))
        .join("/");
}

function createDefaultFetcher(baseUrl) {
    const base = baseUrl.endsWith("/") ? baseUrl : `${baseUrl}/`;
    return async (resourcePath) => {
        const clean = toWebResourcePath(resourcePath);
        const url = `${base}${clean}`;
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(
                `Failed to fetch generator resource "${clean}" (${response.status} ${response.statusText}) from ${url}`,
            );
        }
        return new Uint8Array(await response.arrayBuffer());
    };
}

export async function generateProject(config = {}, options = {}) {
    const normalized = normalizeConfig(config);
    const requiredResources = new Set();

    core.runProject(
        normalized,
        (resourcePath) => {
            requiredResources.add(resourcePath.replace(/^\/+/, ""));
            return EMPTY_BYTES;
        },
        () => {
        },
    );

    const fetcher =
        options.fetchResource ?? createDefaultFetcher(options.baseUrl ?? getDefaultBaseUrl());

    const resourceList = Array.from(requiredResources);
    const fetchedEntries = await Promise.all(
        resourceList.map(async (resourcePath) => {
            const bytes = await fetcher(toWebResourcePath(resourcePath));
            return [resourcePath, bytes instanceof Uint8Array ? bytes : new Uint8Array(bytes)];
        }),
    );
    const resourceMap = new Map(fetchedEntries);

    const files = [];
    const alerts = core.runProject(
        normalized,
        (resourcePath) => {
            const clean = resourcePath.replace(/^\/+/, "");
            const bytes = resourceMap.get(clean);
            if (!bytes) {
                throw new Error(`Generator resource not loaded: ${clean}`);
            }
            return bytes;
        },
        (path, kind, text, bytes, executable) => {
            files.push({
                path: normalizePath(path),
                kind,
                text: kind === "text" ? text : null,
                bytes: kind === "binary" ? bytes : null,
                executable: Boolean(executable),
            });
        },
    );

    return {
        files,
        alerts: Array.from(alerts),
    };
}

/**
 * Generates a project and packs it into a ZIP Blob using fflate.
 *
 * Returns Promise<{ zip: Blob, alerts: string[], files }>.
 */
export async function generateZip(config = {}, options = {}) {
    const result = await generateProject(config, options);
    const encoder = new TextEncoder();
    const zipInput = {};
    for (const file of result.files) {
        if (!file.path) continue;
        if (file.kind === "dir") {
            zipInput[`${file.path}/`] = [EMPTY_BYTES, {os: 3, attrs: 0o040755 << 16}];
        } else {
            const data =
                file.kind === "text" ? encoder.encode(file.text ?? "") : file.bytes ?? EMPTY_BYTES;
            const mode = file.executable ? 0o100755 : 0o100644;
            zipInput[file.path] = [data, {os: 3, attrs: mode << 16}];
        }
    }
    const zip = new Blob([zipSync(zipInput)], {type: "application/zip"});
    return {zip, ...result};
}
