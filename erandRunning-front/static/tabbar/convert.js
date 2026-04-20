const fs = require('fs');
const path = require('path');

// 简单的SVG到base64转换
function svgToBase64(svgPath) {
  const svgContent = fs.readFileSync(svgPath, 'utf8');
  const base64 = Buffer.from(svgContent).toString('base64');
  return `data:image/svg+xml;base64,${base64}`;
}

// 创建一个简单的HTML文件来预览SVG图标
function createPreviewHTML() {
  const icons = [
    { name: 'home', color: '#999999' },
    { name: 'home-active', color: '#FF6B35' },
    { name: 'order', color: '#999999' },
    { name: 'order-active', color: '#FF6B35' },
    { name: 'profile', color: '#999999' },
    { name: 'profile-active', color: '#FF6B35' }
  ];

  let html = `
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>TabBar 图标预览</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px;
      background-color: #f5f5f5;
    }
    .icon-container {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: 20px;
      margin-top: 20px;
    }
    .icon-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      background-color: white;
      padding: 20px;
      border-radius: 8px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }
    .icon {
      width: 48px;
      height: 48px;
      margin-bottom: 10px;
    }
    .icon-name {
      font-size: 14px;
      color: #333;
    }
    .tabbar-preview {
      display: flex;
      justify-content: space-around;
      width: 100%;
      max-width: 375px;
      background-color: white;
      padding: 10px 0;
      border-top: 1px solid #eee;
      margin-top: 30px;
      border-radius: 8px;
      box-shadow: 0 -2px 4px rgba(0,0,0,0.1);
    }
    .tabbar-item {
      display: flex;
      flex-direction: column;
      align-items: center;
    }
    .tabbar-icon {
      width: 24px;
      height: 24px;
      margin-bottom: 4px;
    }
    .tabbar-text {
      font-size: 12px;
      color: #999;
    }
    .tabbar-item.active .tabbar-text {
      color: #FF6B35;
    }
  </style>
</head>
<body>
  <h1>TabBar 图标预览</h1>
  <div class="icon-container">
`;

  icons.forEach(icon => {
    const svgPath = path.join(__dirname, `${icon.name}.svg`);
    const svgContent = fs.readFileSync(svgPath, 'utf8');
    
    html += `
    <div class="icon-item">
      <div class="icon">${svgContent}</div>
      <div class="icon-name">${icon.name}.svg</div>
    </div>
`;
  });

  html += `
  </div>
  
  <h2>TabBar 预览</h2>
  <div class="tabbar-preview">
    <div class="tabbar-item active">
      <div class="tabbar-icon">${fs.readFileSync(path.join(__dirname, 'home-active.svg'), 'utf8')}</div>
      <div class="tabbar-text">首页</div>
    </div>
    <div class="tabbar-item">
      <div class="tabbar-icon">${fs.readFileSync(path.join(__dirname, 'order.svg'), 'utf8')}</div>
      <div class="tabbar-text">订单</div>
    </div>
    <div class="tabbar-item">
      <div class="tabbar-icon">${fs.readFileSync(path.join(__dirname, 'profile.svg'), 'utf8')}</div>
      <div class="tabbar-text">我的</div>
    </div>
  </div>
</body>
</html>
`;

  fs.writeFileSync(path.join(__dirname, 'preview.html'), html);
  console.log('预览文件已创建: preview.html');
}

// 创建预览文件
createPreviewHTML();

console.log('SVG 图标已创建完成！');
console.log('请使用以下步骤将 SVG 转换为 PNG：');
console.log('1. 在浏览器中打开 preview.html 查看图标效果');
console.log('2. 使用截图工具或在线转换工具将 SVG 转换为 PNG');
console.log('3. 将转换后的 PNG 文件保存为对应的文件名');
console.log('4. 确保文件名为: home.png, home-active.png, order.png, order-active.png, profile.png, profile-active.png');