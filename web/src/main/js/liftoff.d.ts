export interface PlatformInfo {
  id: string;
  description: string;
  order: number;
  isStandard: boolean;
}

export interface LanguageInfo {
  id: string;
  version: string;
}

export interface LibraryInfo {
  id: string;
  name: string;
  group: string;
  version: string;
  url: string;
  official: boolean;
}

export interface TemplateInfo {
  id: string;
  description: string;
}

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
  platforms: PlatformInfo[];
  languages: LanguageInfo[];
  officialExtensions: LibraryInfo[];
  thirdPartyExtensions: LibraryInfo[];
  templates: TemplateInfo[];
}

export interface ValidationResult {
  valid: boolean;
  errors: {
    name?: string;
    rootPackage?: string;
    mainClass?: string;
  };
}

export interface GeneratedEntry {
  path: string;
  kind: "dir" | "text" | "binary";
  text: string | null;
  bytes: Uint8Array | null;
  executable: boolean;
}

export interface TreeDirNode {
  type: "dir";
  path: string;
  children: TreeMap;
}

export interface TreeFileNode {
  type: "file";
  kind: "text" | "binary";
  path: string;
  executable: boolean;
  content?: string;
}

export type TreeNode = TreeDirNode | TreeFileNode;
export type TreeMap = Record<string, TreeNode>;

export interface PreviewOptions {
  includeContent?: boolean;
}

export interface PreviewResult {
  tree: TreeMap;
  files: GeneratedEntry[];
  alerts: string[];
  requiredResources: string[];
}

export interface GenerateOptions {
  baseUrl?: string;
  fetchResource?: (resourcePath: string) => Promise<Uint8Array>;
}

export interface GenerateResult {
  files: GeneratedEntry[];
  tree: TreeMap;
  alerts: string[];
}

export interface ZipOptions extends GenerateOptions {
  outputType?: "uint8array" | "blob";
  JSZip?: unknown;
  fflate?: unknown;
  packZip?: (files: GeneratedEntry[]) => Uint8Array | Blob | Promise<Uint8Array | Blob>;
}

export interface ZipResult extends GenerateResult {
  zip: Uint8Array | Blob;
}

export function getCatalog(): Catalog;
export function isValidProjectName(input: string | null | undefined): boolean;
export function isValidPackageName(input: string | null | undefined): boolean;
export function isValidClassName(input: string | null | undefined): boolean;
export function validateConfig(config?: ProjectConfig): ValidationResult;
export function buildTree(entries: GeneratedEntry[], includeContent?: boolean): TreeMap;
export function previewProject(config?: ProjectConfig, options?: PreviewOptions): PreviewResult;
export function generateProject(config?: ProjectConfig, options?: GenerateOptions): Promise<GenerateResult>;
export function generateZip(config?: ProjectConfig, options?: ZipOptions): Promise<ZipResult>;
