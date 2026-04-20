const fs = require('fs');
const { exec } = require('child_process');

process.env.CI = "true";
process.env.NO_COLOR = "1";

exec('npx vite', { env: process.env }, (err, stdout, stderr) => {
  fs.writeFileSync('error.txt', (err ? err.stack : '') + '\n\nSTDOUT:\n' + stdout + '\n\nSTDERR:\n' + stderr);
});
