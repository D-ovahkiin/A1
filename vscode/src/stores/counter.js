//定义关于counter的store
//跨组件/页面共享状态，并在组件内轻松地触发状态更改。
import { defineStore } from 'pinia'

/*defineStore 是需要传参数的，其中第一个参数是id，就是一个唯一的值，
简单点说就可以理解成是一个命名空间.
第二个参数就是一个对象，里面有三个模块需要处理，第一个是 state，
第二个是 getters，第三个是 actions。
*/
const useUserStore = defineStore("breadcrumb", {
    state: () => ({
        breadcrumbs: [{
            path: "/",
            name: "home",
            label: "首页",
            index: 0
        },
        ],
        cachedview: [],
        tags: [{ name: "home", path: "/", index: 0, label: "首页" }]
    }),
    actions: {
        addBreadcrumb(route) {
            this.breadcrumbs.push(route);
            if (route.path === "/") {

            }
        },
        removeBreadcrumb() {
            this.breadcrumbs = [{
                path: "/",
                name: "home",
                label: "首页",
                index: 0
            },];
        },
        addTag(tag) {
            // Check if the tag already exists by comparing names
            if (!this.tags.some(t => t.label === tag.label)) {
                this.tags.push(tag);
            }
            if (!this.cachedview.includes(tag.name)) {
                this.cachedview.push(tag.name);
            }

        },
        removeTag(tag) {
            const index = this.tags.findIndex(t => t.label === tag.label);
            if (index !== -1) {
                this.tags.splice(index, 1);
                this.cachedview.splice(this.cachedview.indexOf(tag.path), 1);
            }

        },


    }
});

//暴露这个useCounter模块
export default useUserStore 
