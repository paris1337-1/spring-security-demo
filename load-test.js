import http from 'k6/http';
import { check, sleep } from 'k6';
import encoding from 'k6/encoding';
if (!__ENV.USER_PASSWORD) throw new Error('Set USER_PASSWORD');
const auth = 'Basic ' + encoding.b64encode('user1:' + __ENV.USER_PASSWORD);
export const options = { vus: 100, duration: '1m', summaryTrendStats: ['avg','min','med','max','p(95)','p(99)'], thresholds: {http_req_duration:['p(95)<300'],http_req_failed:['rate<0.01']} };
export default function () {
  const r = http.get((__ENV.BASE_URL || 'http://localhost:8085') + '/api/v1/orders?page=0&size=20', {headers:{Authorization:auth}});
  check(r, {'status 200': r => r.status === 200}); sleep(1);
}
