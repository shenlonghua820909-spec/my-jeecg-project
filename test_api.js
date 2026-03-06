const http = require('http');

const options = {
  hostname: 'localhost',
  port: 8080,
  path: encodeURI('/jeecg-boot/sys/discovery/search?keyword=红楼梦&pageNo=1&pageSize=10'),
  method: 'GET',
  headers: {
    'X-Access-Token': 'placeholder'
  }
};

const req = http.request(options, res => {
  let data = '';
  res.on('data', chunk => {
    data += chunk;
  });
  res.on('end', () => {
    console.log(data.substring(0, 1000));
  });
});

req.on('error', error => {
  console.error(error);
});

req.end();
