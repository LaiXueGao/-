try {
  const { execSync } = require('child_process');
  const out = execSync('npx vite', { shell: 'cmd.exe', encoding: 'utf-8', stdio: 'pipe' });
  console.log('STDOUT', out);
} catch (e) {
  console.log('STDERR START>>', e.stderr, '<<STDERR END');
  console.log('STDOUT START>>', e.stdout, '<<STDOUT END');
}
