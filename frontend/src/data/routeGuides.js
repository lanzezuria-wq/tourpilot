import kyoto from '../assets/destinations/kyoto.jpg'
import swiss from '../assets/destinations/swiss.jpg'
import santorini from '../assets/destinations/santorini.jpg'
import { routeImages } from './destinations'

// 文案仅匹配对应的演示线路，不给同城的其他产品套用行程。
const guides = new Map([
  ['南京文化三日游', {
    region: '江苏',
    theme: '人文历史',
    plan: [
      '沿明城墙走到玄武湖，傍晚登台城。',
      '上午参观南京博物院，午后漫步梧桐大道。',
      '从老门东走到夫子庙，沿秦淮河看灯。',
    ],
  }],
  ['杭州西湖一日游', {
    region: '浙江',
    theme: '湖光山色',
    plan: ['从断桥沿白堤走到孤山，午后乘船游湖，在苏堤看日落。'],
  }],
  ['苏州园林两日游', {
    region: '江苏',
    theme: '古典园林',
    plan: [
      '晨游拙政园，沿平江路逛小巷。',
      '在留园看花窗和假山，傍晚漫步山塘街。',
    ],
  }],
])

export function domesticRoute(route) {
  return {
    ...route,
    ...guides.get(route.name),
    image: Object.hasOwn(routeImages, route.destination) ? routeImages[route.destination] : null,
    departures: [],
    pending: true,
    error: '',
  }
}

export const worldRoutes = [
  {
    id: 'swiss',
    name: '瑞士山谷四日游',
    region: '瑞士',
    destination: '劳特布龙嫩',
    theme: '山水自然',
    image: swiss,
    plan: [
      '从因特拉肯出发，沿布里恩茨湖散步。',
      '走进劳特布龙嫩山谷，远眺施陶巴赫瀑布。',
      '前往米伦，在山村步道看雪峰。',
      '在格林德瓦小镇停留，午后返回因特拉肯。',
    ],
  },
  {
    id: 'kyoto',
    name: '京都古都三日游',
    region: '日本',
    destination: '京都',
    theme: '人文历史',
    image: kyoto,
    plan: [
      '从清水寺下山，经二年坂走向八坂塔。',
      '清晨去岚山竹林，午后漫步渡月桥。',
      '游览伏见稻荷大社，回到鸭川边散步。',
    ],
  },
  {
    id: 'santorini',
    name: '圣托里尼两日游',
    region: '希腊',
    destination: '圣托里尼',
    theme: '海岛度假',
    image: santorini,
    plan: [
      '沿费拉的悬崖小路看爱琴海，傍晚去伊亚看日落。',
      '上午走访皮尔戈斯村，午后在卡马里黑沙滩休息。',
    ],
  },
].map((route) => ({
  ...route,
  preview: true,
  days: route.plan.length,
}))

export function matchingDepartures(route, date, budget) {
  if (route.preview) {
    return []
  }
  return route.departures.filter((item) => {
    return (!date || item.startDate === date) && (!budget || item.price <= budget)
  })
}

export function startingPrice(departures) {
  const prices = departures.map((item) => item.price)
  return '¥' + Math.min(...prices).toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}
