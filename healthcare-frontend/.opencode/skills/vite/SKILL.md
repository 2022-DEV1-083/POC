## <!-- Source: Custom — authored for this project, based on antfu/skills -->

name: vite
description: Vite build tool configuration, plugin API, SSR, and Vite 8 Rolldown migration. Use when working with Vite projects, vite.config.ts, Vite plugins, or building libraries/SSR apps with Vite.
tags: [vite, build-tool, bundler, frontend]
categories: [development]

---

# Vite

> Based on Vite 8 beta (Rolldown-powered). Vite 8 uses Rolldown bundler and Oxc transformer.

> **Angular version note:** Angular projects using `@angular/build` (via `@angular-devkit/build-angular`) currently use **Vite 5-6**, not Vite 8. The Vite version is managed internally by Angular's build system. Most of the configuration guidance below still applies, but Vite 8-specific features (Rolldown bundler, Oxc transformer, Environment API) are **not yet available** in Angular/Nx projects. See the "Angular + Vite" section below for Angular-specific guidance.

Vite is a next-generation frontend build tool with fast dev server (native ESM + HMR) and optimized production builds.

## Preferences

- Use TypeScript: prefer `vite.config.ts`
- Always use ESM, avoid CommonJS

## Core

| Topic         | Description                                                                    | Reference                                        |
| ------------- | ------------------------------------------------------------------------------ | ------------------------------------------------ |
| Configuration | `vite.config.ts`, `defineConfig`, conditional configs, `loadEnv`               | [core-config](references/core-config.md)         |
| Features      | `import.meta.glob`, asset queries (`?raw`, `?url`), `import.meta.env`, HMR API | [core-features](references/core-features.md)     |
| Plugin API    | Vite-specific hooks, virtual modules, plugin ordering                          | [core-plugin-api](references/core-plugin-api.md) |

## Build & SSR

| Topic       | Description                                                        | Reference                                    |
| ----------- | ------------------------------------------------------------------ | -------------------------------------------- |
| Build & SSR | Library mode, SSR middleware mode, `ssrLoadModule`, JavaScript API | [build-and-ssr](references/build-and-ssr.md) |

## Advanced

| Topic              | Description                                                         | Reference                                              |
| ------------------ | ------------------------------------------------------------------- | ------------------------------------------------------ |
| Environment API    | Vite 6+ multi-environment support, custom runtimes                  | [environment-api](references/environment-api.md)       |
| Rolldown Migration | Vite 8 changes: Rolldown bundler, Oxc transformer, config migration | [rolldown-migration](references/rolldown-migration.md) |

## Quick Reference

### CLI Commands

```bash
vite              # Start dev server
vite build        # Production build
vite preview      # Preview production build
vite build --ssr  # SSR build
```

### Common Config

```ts
import { defineConfig } from 'vite';

export default defineConfig({
  plugins: [],
  resolve: { alias: { '@': '/src' } },
  server: { port: 3000, proxy: { '/api': 'http://localhost:8080' } },
  build: { target: 'esnext', outDir: 'dist' },
});
```

### Official Plugins

- `@vitejs/plugin-vue` - Vue 3 SFC support
- `@vitejs/plugin-vue-jsx` - Vue 3 JSX
- `@vitejs/plugin-react` - React with Oxc/Babel
- `@vitejs/plugin-react-swc` - React with SWC
- `@vitejs/plugin-legacy` - Legacy browser support

## Angular + Vite

Angular uses Vite internally via `@angular/build` (the `application` builder). You do **not** install Vite directly or create a `vite.config.ts` in Angular projects.

### How Angular Wraps Vite

| Aspect              | What Angular Controls                               | What You Can Configure                                                   |
| ------------------- | --------------------------------------------------- | ------------------------------------------------------------------------ |
| **Dev server**      | Vite dev server started by `ng serve` / `nx serve`  | `port`, `host`, `ssl`, `proxyConfig` in `project.json` or `angular.json` |
| **Build**           | `@angular/build:application` invokes Vite + esbuild | `outputPath`, `assets`, `styles`, `scripts`, `budgets`                   |
| **HMR**             | Enabled by default in dev mode                      | `--hmr` flag (on by default since Angular 19)                            |
| **Vite plugins**    | Angular's plugin is pre-configured                  | `plugins` array in `angular.json` `build` options (limited)              |
| **Resolve aliases** | Managed via `tsconfig.json` `paths`                 | TypeScript path mappings, not Vite `resolve.alias`                       |

### What Applies from This Skill

- **Env variables**: `import.meta.env` works — Angular sets `import.meta.env.MODE`, `import.meta.env.DEV`, `import.meta.env.PROD`
- **Asset imports**: `?raw`, `?url` query suffixes work in Vite-served Angular apps
- **`import.meta.glob`**: Works for dynamic imports in Angular apps
- **Proxy config**: Configure via Angular CLI `proxyConfig`, not `vite.config.ts server.proxy`

### What Does NOT Apply

- **`vite.config.ts`**: Angular projects do not use this file. Configuration goes in `angular.json` / `project.json`
- **Vite 8 / Rolldown**: Angular uses Vite 5-6 internally; Rolldown migration is not applicable yet
- **Environment API** (Vite 6+): Not exposed by Angular's build system
- **Official Vite plugins** (`@vitejs/plugin-vue`, `@vitejs/plugin-react`, etc.): Not applicable — Angular has its own Vite plugin

### Nx + Angular + Vite

In an Nx workspace, the `@nx/angular:application` executor wraps `@angular/build:application`, which in turn wraps Vite:

```
nx serve my-app
  → @nx/angular:dev-server
    → @angular/build:dev-server (Vite dev server)
```

Configure via `project.json`:

```json
{
  "targets": {
    "build": {
      "executor": "@angular-devkit/build-angular:application",
      "options": {
        "browser": "src/main.ts",
        "index": "src/index.html",
        "outputPath": "dist/apps/my-app",
        "tsConfig": "tsconfig.app.json"
      }
    },
    "serve": {
      "executor": "@angular-devkit/build-angular:dev-server",
      "options": {
        "port": 4200,
        "proxyConfig": "proxy.conf.json"
      }
    }
  }
}
```

## Related Skills

| Skill            | When to use together                                                                                                      |
| ---------------- | ------------------------------------------------------------------------------------------------------------------------- |
| **angular**      | Angular's `@angular/build` wraps Vite — see angular skill for component/service patterns, this skill for build internals  |
| **nx-run-tasks** | Nx executors wrap Angular's Vite-based builders — see nx-run-tasks skill for task configuration and running builds/serves |

## Sources & References

Originally based on:

- [antfu/skills](https://github.com/antfu/skills) (MIT License) — Auto-generated skills from official documentation, by Anthony Fu
- Generated from the [Vite repository](https://github.com/vitejs/vite) — Based on Vite 8 beta documentation

Extended for this project: added Angular version warning (Vite 8 vs Angular's Vite 5-6), Angular + Vite integration section covering `@angular/build` wrapping, what applies vs. what doesn't, and Nx + Angular + Vite executor chain.
