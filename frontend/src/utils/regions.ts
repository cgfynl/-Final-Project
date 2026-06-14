export interface StreetOption {
  label: string
  value: string
  children?: RegionNode[]
}

export interface DistrictOption {
  label: string
  value: string
  streets: StreetOption[]
}

export interface CityOption {
  label: string
  value: string
  districts: DistrictOption[]
}

export interface ProvinceOption {
  label: string
  value: string
  cities: CityOption[]
}

export interface RegionNode {
  label: string
  value: string
  children?: RegionNode[]
}

export const regionOptions: ProvinceOption[] = [
  {
    label: '广东省',
    value: '广东省',
    cities: [
      {
        label: '广州市',
        value: '广州市',
        districts: [
          { label: '天河区', value: '天河区', streets: streetList(['石牌街道', '林和街道', '五山街道']) },
          { label: '越秀区', value: '越秀区', streets: streetList(['北京街道', '东山街道', '洪桥街道']) },
          { label: '海珠区', value: '海珠区', streets: streetList(['赤岗街道', '新港街道', '江南中街道']) }
        ]
      },
      {
        label: '深圳市',
        value: '深圳市',
        districts: [
          { label: '南山区', value: '南山区', streets: streetList(['粤海街道', '桃源街道', '南头街道']) },
          { label: '福田区', value: '福田区', streets: streetList(['华强北街道', '莲花街道', '香蜜湖街道']) },
          { label: '宝安区', value: '宝安区', streets: streetList(['新安街道', '西乡街道', '福永街道']) }
        ]
      },
      {
        label: '佛山市',
        value: '佛山市',
        districts: [
          { label: '禅城区', value: '禅城区', streets: streetList(['祖庙街道', '石湾镇街道', '张槎街道']) },
          { label: '南海区', value: '南海区', streets: streetList(['桂城街道', '狮山镇', '大沥镇']) }
        ]
      }
    ]
  },
  {
    label: '湖南省',
    value: '湖南省',
    cities: [
      {
        label: '长沙市',
        value: '长沙市',
        districts: [
          { label: '岳麓区', value: '岳麓区', streets: streetList(['望月湖街道', '梅溪湖街道', '麓谷街道']) },
          { label: '芙蓉区', value: '芙蓉区', streets: streetList(['定王台街道', '马王堆街道', '东屯渡街道']) }
        ]
      },
      {
        label: '株洲市',
        value: '株洲市',
        districts: [
          { label: '天元区', value: '天元区', streets: streetList(['嵩山路街道', '泰山路街道', '栗雨街道']) },
          { label: '荷塘区', value: '荷塘区', streets: streetList(['月塘街道', '茨菇塘街道', '桂花街道']) }
        ]
      }
    ]
  },
  {
    label: '北京市',
    value: '北京市',
    cities: [
      {
        label: '北京市',
        value: '北京市',
        districts: [
          { label: '朝阳区', value: '朝阳区', streets: streetList(['望京街道', '三里屯街道', '建外街道']) },
          { label: '海淀区', value: '海淀区', streets: streetList(['中关村街道', '学院路街道', '清河街道']) },
          { label: '东城区', value: '东城区', streets: streetList(['东华门街道', '景山街道', '安定门街道']) }
        ]
      }
    ]
  },
  {
    label: '上海市',
    value: '上海市',
    cities: [
      {
        label: '上海市',
        value: '上海市',
        districts: [
          { label: '浦东新区', value: '浦东新区', streets: streetList(['陆家嘴街道', '张江镇', '花木街道']) },
          { label: '黄浦区', value: '黄浦区', streets: streetList(['南京东路街道', '外滩街道', '半淞园路街道']) },
          { label: '徐汇区', value: '徐汇区', streets: streetList(['徐家汇街道', '漕河泾街道', '湖南路街道']) }
        ]
      }
    ]
  },
  {
    label: '四川省',
    value: '四川省',
    cities: [
      {
        label: '成都市',
        value: '成都市',
        districts: [
          { label: '锦江区', value: '锦江区', streets: streetList(['春熙路街道', '书院街街道', '沙河街道']) },
          { label: '武侯区', value: '武侯区', streets: streetList(['玉林街道', '望江路街道', '火车南站街道']) },
          { label: '高新区', value: '高新区', streets: streetList(['桂溪街道', '石羊街道', '芳草街街道']) }
        ]
      },
      {
        label: '绵阳市',
        value: '绵阳市',
        districts: [
          { label: '涪城区', value: '涪城区', streets: streetList(['城厢街道', '工区街道', '石塘街道']) },
          { label: '游仙区', value: '游仙区', streets: streetList(['富乐街道', '涪江街道', '小枧镇']) }
        ]
      }
    ]
  }
]

export function regionToText(values: string[]) {
  return values.filter(Boolean).join(' ')
}

export function textToRegionValues(text?: string) {
  if (!text) return []
  const parts = text.split(/\s+/).filter(Boolean)
  if (parts.length >= 4) return parts.slice(0, 4)
  return []
}

function streetList(names: string[]): StreetOption[] {
  return names.map((name) => ({ label: name, value: name }))
}

export const cascaderRegionOptions: RegionNode[] = regionOptions.map((province) => ({
  label: province.label,
  value: province.value,
  children: province.cities.map((city) => ({
    label: city.label,
    value: city.value,
    children: city.districts.map((district) => ({
      label: district.label,
      value: district.value,
      children: district.streets.map((street) => ({
        label: street.label,
        value: street.value
      }))
    }))
  }))
}))
