import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch

fig, ax = plt.subplots(figsize=(22, 14))
ax.set_xlim(0, 22)
ax.set_ylim(0, 14)
ax.axis('off')

def draw_box(ax, x, y, w, h, text, fontsize=11, vertical=False, color='white', edgecolor='black', lw=1.2):
    box = FancyBboxPatch((x - w/2, y - h/2), w, h,
                         boxstyle="square,pad=0",
                         linewidth=lw, edgecolor=edgecolor, facecolor=color)
    ax.add_patch(box)
    if vertical:
        # 竖排文字：每个字一行
        lines = list(text)
        display_text = '\n'.join(lines)
        ax.text(x, y, display_text, ha='center', va='center',
                fontsize=fontsize, fontfamily='WenQuanYi Zen Hei',
                linespacing=1.1)
    else:
        ax.text(x, y, text, ha='center', va='center',
                fontsize=fontsize, fontfamily='WenQuanYi Zen Hei')

def draw_line(ax, x1, y1, x2, y2):
    ax.plot([x1, x2], [y1, y2], 'k-', linewidth=1.0)

# ── 第一层：顶层 ──
top_x, top_y = 11, 12.5
top_w, top_h = 3.2, 0.7
draw_box(ax, top_x, top_y, top_w, top_h, '房屋租售平台', fontsize=13)

# ── 第二层：三个角色 ──
L2_y = 10.8
L2_w, L2_h = 3.0, 0.65
roles = [
    (5.5,  '用户功能'),
    (11.0, '房东功能'),
    (16.5, '管理员功能'),
]

for rx, rname in roles:
    draw_box(ax, rx, L2_y, L2_w, L2_h, rname, fontsize=12)
    # 连线：顶层底部 → 第二层顶部（折线）
    draw_line(ax, top_x, top_y - top_h/2, top_x, (top_y - top_h/2 + L2_y + L2_h/2)/2)
    draw_line(ax, top_x, (top_y - top_h/2 + L2_y + L2_h/2)/2, rx, (top_y - top_h/2 + L2_y + L2_h/2)/2)
    draw_line(ax, rx, (top_y - top_h/2 + L2_y + L2_h/2)/2, rx, L2_y + L2_h/2)

# ── 第三层：子功能（竖排文字） ──
L3_y_top = 9.8   # 第三层矩形框顶部 y
box_w = 1.05
box_h = 3.8      # 高度足够容纳竖排文字

user_funcs    = ['注册和登录','个人信息管理','房源列表与搜索','看房预约','房源收藏','房源租赁与购买','消息管理']
landlord_funcs= ['注册和登录','个人信息管理','房源发布','房源管理','预约管理','房源业务管理','消息管理']
admin_funcs   = ['登录','个人信息管理','房源审核','用户管理','数据分析','消息管理']

def place_L3(ax, parent_x, parent_y, parent_h, funcs, total_width=5.5):
    n = len(funcs)
    spacing = total_width / n
    start_x = parent_x - total_width/2 + spacing/2
    box_y = L3_y_top - box_h/2

    # 水平连接线（在各子框顶部）
    xs = [start_x + i*spacing for i in range(n)]
    draw_line(ax, xs[0], box_y + box_h/2, xs[-1], box_y + box_h/2)

    for i, (fx, fname) in enumerate(zip(xs, funcs)):
        draw_box(ax, fx, box_y, box_w, box_h, fname, fontsize=8.5, vertical=True)
        # 竖线：水平线 → 框顶
        draw_line(ax, fx, box_y + box_h/2, fx, box_y + box_h/2)

    # 从父节点底部到水平线的竖线
    mid_y = (parent_y - parent_h/2 + box_y + box_h/2) / 2
    draw_line(ax, parent_x, parent_y - parent_h/2, parent_x, box_y + box_h/2)

place_L3(ax, 5.5,  L2_y, L2_h, user_funcs,     total_width=7.2)
place_L3(ax, 11.0, L2_y, L2_h, landlord_funcs, total_width=7.2)
place_L3(ax, 16.5, L2_y, L2_h, admin_funcs,    total_width=6.2)

plt.tight_layout()
plt.savefig('system_structure_diagram.png', dpi=550, bbox_inches='tight',
            facecolor='white')
print("图片已保存为 system_structure_diagram.png")
