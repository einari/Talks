import 'reflect-metadata';
import { CratisApplication } from '@cratis/platform';
import { metadata } from './Features/generatedMetadata.js';

// Arc turns the @command and @readModel types into HTTP endpoints; Chronicle stores the facts and builds the read models.
const eventStore = 'TimelineDemoTypeScript';
const connectionString = process.env.CHRONICLE_CONNECTION_STRING ?? 'chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100';

const builder = CratisApplication.createBuilder({ development: true }, { eventStore, connectionString });
builder.useGeneratedMetadata(metadata);
await builder.discover(new URL('./Features/', import.meta.url));
const app = await builder.build();

await app.run({ port: Number(process.env.PORT ?? 5400) });
