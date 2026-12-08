// Copies the seed data to mock/db.json so every json-server run starts from the same state.
import { copyFileSync } from 'node:fs';

copyFileSync('mock/db.seed.json', 'mock/db.json');
console.log('mock/db.json reset from mock/db.seed.json');
