import { createRouter, createWebHistory } from 'vue-router'
import Login from '../components/AppLogin.vue'  // 登录页面
import Index from '../components/AppIndex.vue'   // 主页
import Home from '../components/AppHome.vue'   // 个人中心
import store from '../store'


// 组件映射表（需要导入所有组件）
import AdminManger from '@/components/admin/AdminManger.vue'
import UserManger from '@/components/user/UserManger.vue'
import StorageManger from '@/components/storage/StorageManger.vue'
import GoodsType from '@/components/goodstype/GoodsType.vue'
import GoodsManger from '@/components/goods/GoodsManger.vue'
import RecordManger from '@/components/record/RecordManger.vue'

const componentMap = {
    'admin/AdminManger.vue': AdminManger,
    'user/UserManger.vue': UserManger,
    'storage/StorageManger.vue': StorageManger,
    'goodstype/GoodsType.vue': GoodsType,
    'goods/GoodsManger.vue': GoodsManger,
    'record/RecordManger.vue': RecordManger
}

const routes = [
    {
        path: '/',
        name: 'Login',
        component: Login
    },
    {
        path: '/Index',
        name: 'Index',
        component: Index,
        children:[
            {
                path: 'Home',
                name: 'home',
                meta: {
                    title: "首页"
                },
                component: Home
            }
        ]
    },
    //重定向
    {
        path: '/Home',
        redirect: '/Index/Home'
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 标记是否已经添加过动态路由,防止重复添加路由
let dynamicRoutesAdded = false

// 添加动态路由的函数
function addDynamicRoutes(menuList) {
    //如果没有菜单数据或者已经添加了就直接返回
    if (!menuList || menuList.length === 0 || dynamicRoutesAdded) return

    console.log('添加动态路由:', menuList)

    // 获取当前已存在的所有路由
    const existingRoutes = router.getRoutes()
    //用Set存储已存在的路由名
    const existingNames = new Set(existingRoutes.map(r => r.name))

    //遍历菜单,逐个添加路由
    menuList.forEach(menu => {
        if (existingNames.has(menu.menuName)) {
            return // 已存在就跳过
        }

        //通过组件映射表找到真正的组件
        const component = componentMap[menu.menuComponent]
        if (component) {
            router.addRoute('Index', {
                path: menu.menuClick,
                name: menu.menuName,
                component: component,
                meta: { title: menu.menuName }
            })
            console.log('添加成功:', menu.menuName)
        }
    })

    //避免重复添加
    dynamicRoutesAdded = true
}

// 路由守卫 - 关键在这里！
router.beforeEach(async (to, from, next) => {
    // 如果是登录页，直接放行
    if (to.path === '/') {
        return next()
    }

    //如果不是登录页,动态处理
    // 获取菜单数据
    let menu = store.state.menu

    // 如果 store 里没有，试试从 localStorage 读
    if (!menu || menu.length === 0) {
        try {
            const saved = localStorage.getItem('vuex')
            if (saved) {
                //把字符串解析成JavaScript对象
                const parsed = JSON.parse(saved)
                //从解析对象中取出menu数组,如果没有就赋空数组
                menu = parsed.menu || []
            }
        } catch (e) {
            console.error('读取localStorage失败:', e)
        }
    }

    // 如果有菜单但还没添加路由
    if (menu && menu.length > 0 && !dynamicRoutesAdded) {
        addDynamicRoutes(menu)

        // 重点：next({ ...to, replace: true })
        // 这样会重新进入当前路由，此时动态路由已经添加成功了
        return next({ ...to, replace: true })
    }

    // 检查目标路由是否存在
    const hasRoute = router.getRoutes().some(route => route.name === to.name)

    if (!hasRoute && to.name) {
        console.warn('路由不存在，尝试重新添加:', to.name)
        // 尝试重新添加
        addDynamicRoutes(menu)
        // 再次尝试进入
        return next({ ...to, replace: true })
    }

    next()
})


export default router