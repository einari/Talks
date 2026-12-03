import { defineConfig } from 'vitest/config';

export default defineConfig({
    test: {
        globals: true,
        include: ['Features/**/for_*/**/*.kernel.ts'],
        setupFiles: ['reflect-metadata'],
        fileParallelism: false
    }
});
