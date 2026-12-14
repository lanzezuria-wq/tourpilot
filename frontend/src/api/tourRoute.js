export async function getTourRoutes(){
    const response = await fetch('/api/tour-routes')
    if (!response.ok){
        throw new Error('获取旅游路线失败')
    }

    return await response.json()
}