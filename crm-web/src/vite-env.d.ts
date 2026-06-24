/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_CRM_API_BASE_URL?: string;
  readonly VITE_CRM_USE_REAL_API?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
