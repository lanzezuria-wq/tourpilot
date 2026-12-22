import guilin from '../assets/destinations/guilin.jpg'
import beihai from '../assets/destinations/beihai.jpg'
import nanning from '../assets/destinations/nanning.jpg'
import sanya from '../assets/destinations/sanya.jpg'
import hangzhou from '../assets/destinations/hangzhou.jpg'
import suzhou from '../assets/destinations/suzhou.jpg'
import nanjing from '../assets/destinations/nanjing.jpg'

export const destinations = [
  {
    slug: 'guilin',
    name: '桂林',
    latin: 'Guilin',
    province: '广西',
    landscape: '山水',
    image: guilin,
    alt: '晨光照亮桂林的山峦与河湾',
    line: '沿漓江慢行，看山峰一座座落进水里。',
    intro: '想看开阔的山水，可以把清晨留给漓江。到了阳朔，沿遇龙河畔的田野走一段，傍晚再到西街找一碗桂林米粉。',
    places: ['漓江', '遇龙河', '阳朔西街'],
    analysis: 'guangxi/guilin',
    insight: '查看桂林历年客流',
  },
  {
    slug: 'beihai',
    name: '北海',
    latin: 'Beihai',
    province: '广西',
    landscape: '海岸',
    image: beihai,
    alt: '北海海面上，夕阳在渔船之间投下金色倒影',
    line: '从骑楼老街走向海边，等一场橘色的日落。',
    intro: '上午穿过珠海路的骑楼，下午去银滩散步。想去涠洲岛看火山海岸，建议另留一天，出行前再确认往返船班。',
    places: ['北海老街', '银滩', '涠洲岛'],
    analysis: 'beihai',
    insight: '查看北海客源分布',
  },
  {
    slug: 'nanning',
    name: '南宁',
    latin: 'Nanning',
    province: '广西',
    landscape: '人文',
    image: nanning,
    alt: '南宁三街两巷的骑楼和沿街店铺',
    line: '在三街两巷的灯火里，尝一碗热腾腾的老友粉。',
    intro: '从青秀山的树荫下出发，到邕江边吹吹风。入夜后逛三街两巷，顺着骑楼看老南宁的街巷与小店。',
    places: ['青秀山', '邕江', '三街两巷'],
    analysis: 'guangxi/nanning',
    insight: '查看南宁历年客流',
  },
  {
    slug: 'sanya',
    name: '三亚',
    latin: 'Sanya',
    province: '海南',
    landscape: '海岛',
    image: sanya,
    alt: '三亚海滩的椰树、白沙和远山',
    line: '把午后留给椰影，沿着三亚湾等晚风。',
    intro: '喜欢海边散步，可以先去亚龙湾看海，再挑一个傍晚去椰梦长廊。若想在高处看海湾和城市，就把鹿回头安排在日落前。',
    places: ['亚龙湾', '椰梦长廊', '鹿回头'],
    analysis: 'sanya',
    insight: '查看三亚过夜游客趋势',
  },
]

export const routeImages = {
  杭州: hangzhou,
  苏州: suzhou,
  南京: nanjing,
}
