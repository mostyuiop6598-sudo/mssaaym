/** @type {import('next').NextConfig} */
// Set NEXT_PUBLIC_BASE_PATH=/<repo> when deploying under a sub-path (GitHub Pages).
const basePath = process.env.NEXT_PUBLIC_BASE_PATH || '';

const nextConfig = {
  output: 'export',
  images: { unoptimized: true },
  trailingSlash: true,
  basePath,
};

export default nextConfig;
