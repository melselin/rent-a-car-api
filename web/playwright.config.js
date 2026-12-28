import { defineConfig } from "@playwright/test";

/** Runs against the whole application, started with `docker compose up`. */
export default defineConfig({
  testDir: "e2e",
  use: { baseURL: process.env.SITE ?? "http://localhost:8080", locale: "en-GB", trace: "retain-on-failure" },
});
