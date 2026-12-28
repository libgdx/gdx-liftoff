export interface CatalogOption {
  id: string;
  label: string;
  description: string;
}

export interface PlatformOption extends CatalogOption {
  order: number;
  isStandard: boolean;
  required: boolean;
}

export interface LanguageOption extends CatalogOption {
  version: string;
  url: string;
}

export interface LibraryOption extends CatalogOption {
  name: string;
  group: string;
  version: string;
  url: string;
  official: boolean;
  keywords: string[];
}

export interface TemplateOption extends CatalogOption {}

export interface ProjectConfig {
  name?: string;
  rootPackage?: string;
  mainClass?: string;
  androidSdk?: string;
  platforms?: string[];
  languages?: string[];
  languageVersions?: Record<string, string>;
  officialExtensions?: string[];
  thirdPartyExtensions?: string[];
  template?: string;
  version?: string;
  gdxVersion?: string;
  javaVersion?: string;
  gwtPluginVersion?: string;
  serverJavaVersion?: string;
  desktopJavaVersion?: string;
  generateSkin?: boolean;
  generateReadme?: boolean;
  generateEditorConfig?: boolean;
  indentSize?: number;
  requiresGL30?: boolean;
  includeGradleWrapper?: boolean;
  gradleTasks?: string[];
}

export interface Catalog {
  defaults: Required<ProjectConfig>;
  platforms: PlatformOption[];
  languages: LanguageOption[];
  officialExtensions: LibraryOption[];
  thirdPartyExtensions: LibraryOption[];
  templates: TemplateOption[];
}

export interface ValidationResult {
  valid: boolean;
  errors: {
    name?: string;
    rootPackage?: string;
    mainClass?: string;
    javaVersion?: string;
  };
}

export interface GeneratedEntry {
  path: string;
  kind: "dir" | "text" | "binary";
  text: string | null;
  bytes: Uint8Array | null;
  executable: boolean;
}

export interface GenerateOptions {
  baseUrl?: string;
  fetchResource?: (resourcePath: string) => Promise<Uint8Array>;
}

export interface GenerateResult {
  files: GeneratedEntry[];
  alerts: string[];
}

export interface ZipResult extends GenerateResult {
  zip: Blob;
}

export function getCatalog(options?: GenerateOptions): Promise<Catalog>;
export function isValidProjectName(input: string | null | undefined): boolean;
export function isValidPackageName(input: string | null | undefined): boolean;
export function isValidClassName(input: string | null | undefined): boolean;
export function validateConfig(config?: ProjectConfig): ValidationResult;
export function generateProject(config?: ProjectConfig, options?: GenerateOptions): Promise<GenerateResult>;
export function generateZip(config?: ProjectConfig, options?: GenerateOptions): Promise<ZipResult>;
