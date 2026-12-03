import { defineConfig } from 'vitest/config';

// `npm test` runs everything that needs no kernel. `npm run test:kernel` runs the *.kernel.ts specs against Chronicle.
export default defineConfig({
    test: {
        globals: true,
        include: ['Features/**/for_*/**/*.ts'],
        exclude: ['Features/**/*.kernel.ts', 'node_modules/**'],
        setupFiles: ['reflect-metadata']
    }
});
