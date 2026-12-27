import * as core from "./liftoff-core.js";

let cachedCatalog = null;

/**
 * Returns the static Liftoff catalog (defaults, platforms, languages,
 * officialExtensions, thirdPartyExtensions, templates).
 */
export function getCatalog() {
  if (!cachedCatalog) {
    cachedCatalog = JSON.parse(core.getCatalogJson());
  }
  return cachedCatalog;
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
 * Validates the core naming fields of a project configuration.
 * Returns { valid: boolean, errors: { name?: string, rootPackage?: string, mainClass?: string } }.
 */
export function validateConfig(config = {}) {
  const defaults = getCatalog().defaults;
  const name = config.name ?? defaults.name;
  const rootPackage = config.rootPackage ?? defaults.rootPackage;
  const mainClass = config.mainClass ?? defaults.mainClass;

  const errors = {};
  if (!isValidProjectName(name)) {
    errors.name = "Invalid project name.";
  }
  if (!isValidPackageName(rootPackage)) {
    errors.rootPackage = "Invalid package name.";
  }
  if (!isValidClassName(mainClass)) {
    errors.mainClass = "Invalid main class name.";
  }
  return {
    valid: Object.keys(errors).length === 0,
    errors,
  };
}

function normalizeConfig(input = {}) {
  const d = getCatalog().defaults;
  const javaVersion = String(input.javaVersion ?? d.javaVersion);
  const langVersions = { ...d.languageVersions, ...(input.languageVersions ?? {}) };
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

function sortTree(node) {
  if (node.type !== "dir") return node;
  const entries = Object.entries(node.children).sort(([nameA, a], [nameB, b]) => {
    if (a.type !== b.type) {
      return a.type === "dir" ? -1 : 1;
    }
    return nameA.localeCompare(nameB);
  });
  const sorted = {};
  for (const [key, child] of entries) {
    sorted[key] = sortTree(child);
  }
  return { ...node, children: sorted };
}

/**
 * Converts a flat list of generated entries into a nested directory/file tree object.
 * Directories have shape { type: "dir", path, children: { [name]: node } }.
 * Files have shape { type: "file", kind: "text" | "binary", path, executable, content? }.
 */
export function buildTree(entries, includeContent = true) {
  const root = { type: "dir", path: "", children: {} };

  for (const entry of entries) {
    const cleanPath = normalizePath(entry.path);
    if (!cleanPath) continue;

    const parts = cleanPath.split("/");
    let current = root;

    for (let i = 0; i < parts.length; i++) {
      const part = parts[i];
      const isLast = i === parts.length - 1;
      const partialPath = parts.slice(0, i + 1).join("/");

      if (!isLast || entry.kind === "dir") {
        if (!current.children[part] || current.children[part].type !== "dir") {
          current.children[part] = { type: "dir", path: partialPath, children: {} };
        }
        current = current.children[part];
      } else {
        const fileNode = {
          type: "file",
          kind: entry.kind,
          path: partialPath,
          executable: Boolean(entry.executable),
        };
        if (includeContent && entry.kind === "text" && entry.text !== null && entry.text !== undefined) {
          fileNode.content = entry.text;
        }
        current.children[part] = fileNode;
      }
    }
  }

  return sortTree(root).children;
}

const EMPTY_BYTES = new Uint8Array(0);

/**
 * Runs a synchronous dry-run of project generation without fetching any static assets.
 * Useful for live file-tree previews as the user toggles options.
 *
 * Returns { tree, files, alerts, requiredResources }.
 */
export function previewProject(config = {}, options = {}) {
  const normalized = normalizeConfig(config);
  const includeContent = options.includeContent !== false;
  const requiredResources = new Set();
  const files = [];

  const alerts = core.runProject(
    normalized,
    (resourcePath) => {
      requiredResources.add(resourcePath.replace(/^\/+/, ""));
      return EMPTY_BYTES;
    },
    (path, kind, text, _bytes, executable) => {
      files.push({
        path: normalizePath(path),
        kind,
        text: kind === "text" ? text : null,
        bytes: null,
        executable: Boolean(executable),
      });
    },
  );

  return {
    tree: buildTree(files, includeContent),
    files,
    alerts: Array.from(alerts),
    requiredResources: Array.from(requiredResources),
  };
}

function createDefaultFetcher(baseUrl) {
  const base = baseUrl.endsWith("/") ? baseUrl : `${baseUrl}/`;
  return async (resourcePath) => {
    const clean = resourcePath.replace(/^\/+/, "");
    const url = `${base}${clean}`;
    const response = await fetch(url);
    if (!response.ok) {
      throw new Error(`Failed to fetch generator resource "${clean}" (${response.status} ${response.statusText}) from ${url}`);
    }
    return new Uint8Array(await response.arrayBuffer());
  };
}

/**
 * Generates all project files asynchronously using the two-pass dry-run strategy:
 * 1. Synchronous dry-run to discover which static generator resources are needed.
 * 2. Parallel fetch of only those resources.
 * 3. Synchronous real generation with fetched bytes.
 *
 * Options:
 * - baseUrl: base URL where the `generator/` folder is served (default: relative to this module).
 * - fetchResource: custom async `(resourcePath: string) => Promise<Uint8Array>` loader.
 *
 * Returns Promise<{ files, tree, alerts }>.
 */
export async function generateProject(config = {}, options = {}) {
  const normalized = normalizeConfig(config);
  const requiredResources = new Set();

  core.runProject(
    normalized,
    (resourcePath) => {
      requiredResources.add(resourcePath.replace(/^\/+/, ""));
      return EMPTY_BYTES;
    },
    () => {},
  );

  const defaultBase =
    typeof import.meta !== "undefined" && import.meta.url
      ? new URL("./", import.meta.url).href
      : "./";
  const fetcher = options.fetchResource ?? createDefaultFetcher(options.baseUrl ?? defaultBase);

  const resourceList = Array.from(requiredResources);
  const fetchedEntries = await Promise.all(
    resourceList.map(async (resourcePath) => {
      const bytes = await fetcher(resourcePath);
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
    tree: buildTree(files, true),
    alerts: Array.from(alerts),
  };
}

/**
 * Generates a project and packs it into a ZIP archive using an external JS zip library.
 *
 * Supports:
 * - `options.packZip(files)` custom async/sync packer returning Uint8Array | Blob
 * - `options.JSZip` or `globalThis.JSZip` (JSZip constructor; sets Unix 0755 permissions on executables)
 * - `options.fflate` or `globalThis.fflate` (fflate module with `zipSync`; sets Unix 0755 permissions)
 *
 * Options also include `outputType`: "uint8array" (default) | "blob" (for JSZip / browser downloads).
 *
 * Returns Promise<{ zip: Uint8Array | Blob, alerts: string[], files, tree }>.
 */
export async function generateZip(config = {}, options = {}) {
  const result = await generateProject(config, options);
  const outputType = options.outputType ?? "uint8array";

  if (typeof options.packZip === "function") {
    const zip = await options.packZip(result.files);
    return { zip, ...result };
  }

  const JSZipCtor = options.JSZip ?? globalThis.JSZip;
  if (JSZipCtor) {
    const archive = new JSZipCtor();
    for (const file of result.files) {
      if (!file.path) continue;
      if (file.kind === "dir") {
        archive.folder(file.path);
      } else {
        const data = file.kind === "text" ? file.text ?? "" : file.bytes ?? EMPTY_BYTES;
        archive.file(file.path, data, {
          unixPermissions: file.executable ? "755" : "644",
        });
      }
    }
    const zip = await archive.generateAsync({
      type: outputType === "blob" ? "blob" : "uint8array",
      platform: "UNIX",
      compression: "DEFLATE",
    });
    return { zip, ...result };
  }

  const fflateLib = options.fflate ?? globalThis.fflate;
  if (fflateLib && typeof fflateLib.zipSync === "function") {
    const encoder = new TextEncoder();
    const zipInput = {};
    for (const file of result.files) {
      if (!file.path) continue;
      if (file.kind === "dir") {
        zipInput[`${file.path}/`] = [EMPTY_BYTES, { os: 3, attrs: 0o040755 << 16 }];
      } else {
        const data =
          file.kind === "text" ? encoder.encode(file.text ?? "") : file.bytes ?? EMPTY_BYTES;
        const mode = file.executable ? 0o100755 : 0o100644;
        zipInput[file.path] = [data, { os: 3, attrs: mode << 16 }];
      }
    }
    const bytes = fflateLib.zipSync(zipInput);
    const zip =
      outputType === "blob" ? new Blob([bytes], { type: "application/zip" }) : bytes;
    return { zip, ...result };
  }

  throw new Error(
    "No ZIP library available. Pass options.JSZip, options.fflate, or options.packZip, or load JSZip/fflate globally.",
  );
}
