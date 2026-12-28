import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// "./" lets the built site live in any folder. While developing, /api goes to the Java side.
export default defineConfig({
  base: "./",
  plugins: [react()],
  server: { proxy: { "/api": "http://localhost:8081" } },
  build: { chunkSizeWarningLimit: 900 },
});
