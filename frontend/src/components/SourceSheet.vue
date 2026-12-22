<script setup>
import Icon from './Icon.vue'
import SheetDialog from './SheetDialog.vue'

defineEmits(['dismiss'])

const sources = [
  {
    name: '北海 · 客源地月表',
    id: 'B-BH-01',
    scope: '北海市旅游文体局，2025 年 7 月至 2026 年 6 月。每月 10 地，共 120 条。单位为万人天，反映所列客源地的停留规模。',
    links: [
      ['广西数据开放平台', 'https://gxsjkf.dsjfzj.gxzf.gov.cn:8183/opendata/directory/directoryDetail/R450500TAB2025122900035809'],
    ],
  },
  {
    name: '广西 · 各市国内旅游',
    id: 'A-GX-03',
    scope: '广西壮族自治区统计局《广西统计年鉴》。14 市，2010 至 2024 年，共 210 条。2011 至 2014 年和 2016 年取自 2018 版，其余来自 2025 版。',
    links: [
      ['2025 版 · 人次', 'http://tjj.gxzf.gov.cn/tjsj/tjnj/material/tjnj20200415/2025/zk/html/17-08.jpg'],
      ['2025 版 · 花费', 'http://tjj.gxzf.gov.cn/tjsj/tjnj/material/tjnj20200415/2025/zk/html/17-09.jpg'],
      ['2018 版 · 人次', 'http://tjj.gxzf.gov.cn/tjsj/tjnj/material/tjnj20200415/2018/zk/html/17-10.jpg'],
      ['2018 版 · 花费', 'http://tjj.gxzf.gov.cn/tjsj/tjnj/material/tjnj20200415/2018/zk/html/17-11.jpg'],
    ],
  },
  {
    name: '三亚 · 过夜旅游月报',
    id: 'B-SY-01',
    scope: '三亚市旅游和文化广电体育局，2024 年至 2025 年，共 24 份月报。每条对应一个月，统计过夜游客人次与花费。',
    links: [
      ['月度统计目录', 'https://lwj.sanya.gov.cn/wljsite/ydtj/list2.shtml'],
    ],
  },
]

const photos = [
  ['桂林', 'Willian Justen de Vasconcellos', 'vG6-pbX7024'],
  ['北海', 'Alan Wu', 'YsDs2JC5qbI'],
  ['南宁', 'Zhe ZHANG', '1SOdG4sUNcw'],
  ['三亚', 'carl wong', 'cuvSyTHb6_8'],
  ['杭州', 'WU SHANG', 'LsBK1OZFjtU'],
  ['苏州', 'Emma Yang', 'rhVkUFdBPrY'],
  ['南京', 'Akira', '28PPWphsRrU'],
  ['瑞士', 'Jakub Vavra', 'oKiAWVJX49w'],
  ['京都', 'Vincent Yap', 'YrueUZv4ukc'],
  ['圣托里尼', 'Ace Lucas', 'aU5up8OPtWM'],
]
</script>

<template>
  <SheetDialog title="数据来源" @dismiss="$emit('dismiss')">
    <div class="sheet-body">
      <h2>数据来源</h2>
      <p>历史统计用于了解目的地。国内线路和团期来自演示库。海外线路及每日行程为参考内容，均不计入客流分析。</p>
      <section v-for="source in sources" :key="source.id">
        <h3>{{ source.name }} <small>{{ source.id }}</small></h3>
        <p>{{ source.scope }}</p>
        <div class="links">
          <a
            v-for="[label, url] in source.links"
            :key="label"
            :href="url"
            target="_blank"
            rel="noopener noreferrer"
            class="text-action"
          >
            {{ label }}
            <Icon name="external" :size="15" />
          </a>
        </div>
      </section>
      <details>
        <summary>摄影署名 · Unsplash</summary>
        <a
          v-for="[city, photographer, id] in photos"
          :key="id"
          :href="'https://unsplash.com/photos/' + id"
          target="_blank"
          rel="noopener noreferrer"
          class="text-action"
        >
          {{ city }} · {{ photographer }}
          <Icon name="external" :size="15" />
        </a>
      </details>
    </div>
  </SheetDialog>
</template>

<style scoped>
section, details {
  border-top: 1px solid var(--line);
  margin-top: 22px;
  padding-top: 22px;
}

small {
  font-size: 11px;
  color: var(--muted);
  font-weight: 500;
  letter-spacing: 1px;
  margin-left: 5px;
}

.links {
  display: flex;
  flex-wrap: wrap;
  gap: 0 18px;
  margin-top: 6px;
}

summary {
  cursor: pointer;
  min-height: 44px;
  font-weight: 550;
}

details a {
  display: flex;
  margin-top: 4px;
}
</style>
