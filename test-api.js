const http = require('http');

// 测试后端API
const options = {
  hostname: 'localhost',
  port: 8080,
  path: '/api/test-scenarios/statistics',
  method: 'GET'
};

const req = http.request(options, (res) => {
  console.log(`状态码: ${res.statusCode}`);
  
  res.on('data', (d) => {
    process.stdout.write(d);
  });
});

req.on('error', (error) => {
  console.error('请求错误:', error);
});

req.end();