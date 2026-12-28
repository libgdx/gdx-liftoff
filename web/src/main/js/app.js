// @ts-check
import Alpine from "https://cdn.jsdelivr.net/npm/alpinejs@3.14.9/dist/module.esm.js";
import { getCatalog, validateConfig, generateZip } from "./liftoff.js";

/**
 * @typedef {import("./liftoff.d.ts").Catalog} Catalog
 * @typedef {import("./liftoff.d.ts").LibraryOption} LibraryOption
 * @typedef {import("./liftoff.d.ts").ProjectConfig} ProjectConfig
 * @typedef {import("./liftoff.d.ts").ValidationResult} ValidationResult
 */

const STORAGE_KEY = "gdx-liftoff-web-settings";

// Platforms shown by default; all others are tucked behind the "More platforms" toggle.
const PRIMARY_PLATFORM_IDS = new Set(["core", "lwjgl3", "android", "ios", "html"]);

/**
 * @param {Required<ProjectConfig>} defaults
 * @returns {Required<ProjectConfig>}
 */
function loadSettings(defaults) {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return cloneConfig(defaults);
    const parsed = JSON.parse(raw);
    if (parsed && typeof parsed === "object") {
      const merged = cloneConfig({ ...defaults, ...parsed });
      if (!merged.platforms.includes("core")) {
        merged.platforms.unshift("core");
      }
      return merged;
    }
  } catch (_err) {
    // Ignore storage or JSON errors and fall back to defaults.
  }
  return cloneConfig(defaults);
}

/**
 * @param {Required<ProjectConfig>} config
 * @returns {Required<ProjectConfig>}
 */
function cloneConfig(config) {
  return {
    ...config,
    platforms: [...config.platforms],
    languages: [...config.languages],
    languageVersions: { ...config.languageVersions },
    officialExtensions: [...config.officialExtensions],
    thirdPartyExtensions: [...config.thirdPartyExtensions],
    gradleTasks: [...config.gradleTasks],
  };
}

/**
 * @param {ProjectConfig} config
 */
function saveSettings(config) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(config));
  } catch (_err) {
    // Ignore quota or private-mode storage errors.
  }
}

/**
 * @param {LibraryOption} ext
 * @param {string} query
 * @returns {boolean}
 */
function matchesExtension(ext, query) {
  if (!query) return true;
  const terms = query.toLowerCase().split(/\s+/).filter(Boolean);
  const haystack = [
    ext.label,
    ext.description,
    ext.name,
    ext.id,
    ...ext.keywords,
  ]
    .join(" ")
    .toLowerCase();
  return terms.every((term) => haystack.includes(term));
}

/**
 * @param {Blob} blob
 * @param {string} fileName
 */
function downloadBlob(blob, fileName) {
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

Alpine.data("liftoffApp", () => ({
  ready: false,
  /** @type {Catalog | null} */
  catalog: null,
  /** @type {Required<ProjectConfig> | null} */
  config: null,
  showMorePlatforms: false,
  showMoreOptions: false,
  extensionQuery: "",
  showSelectedOnly: false,
  generating: false,
  status: "",
  statusIsError: false,

  async init() {
    const catalog = await getCatalog();
    this.catalog = catalog;
    this.config = loadSettings(catalog.defaults);
    this.ready = true;
  },

  /** @returns {ValidationResult} */
  get validation() {
    if (!this.config) {
      return { valid: false, errors: {} };
    }
    return validateConfig(this.config);
  },

  get primaryPlatforms() {
    return this.catalog
      ? this.catalog.platforms.filter((p) => PRIMARY_PLATFORM_IDS.has(p.id) || p.required)
      : [];
  },

  get extraPlatforms() {
    return this.catalog
      ? this.catalog.platforms.filter((p) => !PRIMARY_PLATFORM_IDS.has(p.id) && !p.required)
      : [];
  },

  get extraPlatformsSelectedCount() {
    if (!this.config) return 0;
    const selected = new Set(this.config.platforms);
    return this.extraPlatforms.filter((p) => selected.has(p.id)).length;
  },

  get selectedTemplateDescription() {
    if (!this.catalog || !this.config) return "";
    const found = this.catalog.templates.find((t) => t.id === this.config?.template);
    return found ? found.description : "";
  },

  get filteredThirdParty() {
    if (!this.catalog || !this.config) return [];
    const selected = new Set(this.config.thirdPartyExtensions);
    const query = this.extensionQuery.trim();
    return this.catalog.thirdPartyExtensions.filter((ext) => {
      if (this.showSelectedOnly && !selected.has(ext.id)) {
        return false;
      }
      return matchesExtension(ext, query);
    });
  },

  persist() {
    if (!this.config) return;
    if (!this.config.platforms.includes("core")) {
      this.config.platforms.unshift("core");
    }
    saveSettings(this.config);
  },

  resetDefaults() {
    if (!this.catalog) return;
    try {
      localStorage.removeItem(STORAGE_KEY);
    } catch (_err) {
      // Ignore storage errors.
    }
    this.config = cloneConfig(this.catalog.defaults);
    this.extensionQuery = "";
    this.showSelectedOnly = false;
    this.status = "Settings reset to defaults.";
    this.statusIsError = false;
  },

  async generate() {
    if (!this.config || !this.validation.valid || this.generating) return;
    this.persist();
    this.generating = true;
    this.status = "Generating ZIP...";
    this.statusIsError = false;

    try {
      const result = await generateZip(this.config);
      const fileName = `${(this.config.name || "gdx-project").trim() || "gdx-project"}.zip`;
      downloadBlob(result.zip, fileName);

      const fileCount = result.files.filter((f) => f.kind !== "dir").length;
      const alertNote = result.alerts.length > 0 ? ` Alerts: ${result.alerts.join(", ")}` : "";
      this.status = `Downloaded ${fileName} (${fileCount} files).${alertNote}`;
      this.statusIsError = false;
    } catch (err) {
      this.status = `Error: ${err instanceof Error ? err.message : String(err)}`;
      this.statusIsError = true;
    } finally {
      this.generating = false;
    }
  },
}));

Alpine.start();
