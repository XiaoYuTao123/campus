import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    { path: '/login', name: 'Login', component: () => import('@/views/Login.vue') },
    { path: '/register', name: 'Register', component: () => import('@/views/Register.vue') },
    { path: '/lab-users', name: 'LabUsers', component: () => import('@/views/LabUsers.vue') },
    {
        path: '/', name: 'Home', component: () => import('@/views/Home.vue'), meta: { requiresAuth: true },
        redirect: '/dashboard',
        children: [
            { path: 'dashboard', component: () => import('@/views/Dashboard.vue') },
            { path: 'menu', component: () => import('@/views/MenuList.vue') },
            { path: 'express', component: () => import('@/views/ExpressTasks.vue') },
            { path: 'trade', component: () => import('@/views/TradeItems.vue') },
            { path: 'lostfound', component: () => import('@/views/LostFound.vue') },
            { path: 'course', component: () => import('@/views/CourseReviews.vue') },
            { path: 'library', component: () => import('@/views/Library.vue') },
            { path: 'club', component: () => import('@/views/ClubActivities.vue') },
            { path: 'qa', component: () => import('@/views/QaChat.vue') },
            { path: 'admin', component: () => import('@/views/AdminPanel.vue') },
            { path: 'merchant-food', component: () => import('@/views/MerchantFood.vue') },
            { path: 'profile', component: () => import('@/views/UserProfile.vue') },
            { path: 'taker-express', component: () => import('@/views/TakerExpress.vue') },
            { path: 'librarian-books', component: () => import('@/views/LibrarianBooks.vue') },
        ]
    },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
    const token = sessionStorage.getItem('token')
    if (to.meta.requiresAuth && !token) return '/login'
})

export default router
