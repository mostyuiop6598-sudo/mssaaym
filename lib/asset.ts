// Prefix for files served from /public (pdf, audio, fonts) when the app is
// hosted under a sub-path such as GitHub Pages' /mssaaym.
export const BASE_PATH = process.env.NEXT_PUBLIC_BASE_PATH ?? '';

/** Turn an absolute public path like "/audio/db-1.mp3" into a basePath-aware URL. */
export const asset = (path: string): string => (path.startsWith('/') ? BASE_PATH + path : path);
