/** @type {import('next').NextConfig} */
// Set NEXT_PUBLIC_BASE_PATH=/<repo> when deploying under a sub-path (GitHub Pages).
const basePath = process.env.NEXT_PUBLIC_BASE_PATH || '';

const nextConfig = {
  output: 'export',
  images: { unoptimized: true },
  trailingSlash: true,
  basePath,
  // pdf.js ships a node-only `canvas` require that the browser build never uses.
  webpack: (config) => {
    config.resolve.alias = { ...(config.resolve.alias || {}), canvas: false };
    return config;
  },
};

export default nextConfig;
