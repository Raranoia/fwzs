import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches

plt.rcParams['font.sans-serif'] = ['WenQuanYi Zen Hei', 'SimHei', 'PingFang SC', 'Noto Sans CJK SC', 'DejaVu Sans']
plt.rcParams['axes.unicode_minus'] = False

fig, ax = plt.subplots(figsize=(22, 14))
ax.set_xlim(0, 22)
ax.set_ylim(0, 14)
ax.axis('off')

def draw_box(ax, x, y, w, h, text, fontsize=11, vertical=False, color='white'):
    rect = mpatches.FancyBboxPatch((x, y), w, h,
                                    boxstyle="square,pad=0.05",
                                    linewidth=1.2, edgecolor='black',
                                    facecolor=color)
    ax.add_patch(rect)
    if vertical:
        # 竖排文字：每个字一行
        lines = '\n'.join(list(text))
        ax.text(x + w/2, y + h/2, lines,
                ha='center', va='center', fontsize=fontsize,
                family='sans-serif')
    else:
        ax.text(x + w/2, y + h/2, text,
                ha='center', va='center', fontsize=fontsize,
                family='sans-serif')

def draw_line(ax, x1, y1, x2, y2):
    ax.plot([x1, x2], [y1, y2], 'k-', linewidth=1.2)

# ── 顶层 ──
top_x, top_y, top_w, top_h = 9.0, 12.0, 4.0, 1.2
draw_box(ax, top_x, top_y, top_w, top_h, '房屋租售平台', fontsize=14, color='#D6E4F0')

# ── 第二层 ──
L2 = [
    {'label': '用户功能',   'cx': 3.5},
    {'label': '房东功能',   'cx': 11.0},
    {'label': '管理员功能', 'cx': 18.5},
]
l2_w, l2_h = 3.0, 1.0
l2_y = 9.8

for item in L2:
    bx = item['cx'] - l2_w/2
    draw_box(ax, bx, l2_y, l2_w, l2_h, item['label'], fontsize=12, color='#EBF5FB')
    # 连线：顶层底部中心 → 第二层顶部中心
    draw_line(ax, top_x + top_w/2, top_y, item['cx'], l2_y + l2_h)

# ── 第三层 ──
user_funcs  = ['注册和登录','个人信息管理','房源列表与搜索','看房预约','房源收藏','房源租赁与购买','消息管理']
landlord_funcs = ['注册和登录','个人信息管理','房源发布','房源管理','预约管理','房源业务管理','消息管理']
admin_funcs = ['登录','个人信息管理','房源审核','用户管理','数据分析','消息管理']

groups = [
    {'funcs': user_funcs,     'cx': 3.5},
    {'funcs': landlord_funcs, 'cx': 11.0},
    {'funcs': admin_funcs,    'cx': 18.5},
]

l3_w = 1.4   # 竖排框宽
l3_h = 4.5   # 竖排框高（足够放多个字）
l3_top_y = 4.8  # 第三层框顶部 y

for g_idx, group in enumerate(groups):
    funcs = group['funcs']
    n = len(funcs)
    total_width = n * l3_w + (n - 1) * 0.3
    start_x = group['cx'] - total_width / 2

    # 水平连接线（第二层底部 → 各子功能顶部）
    l2_bottom_y = l2_y
    l3_top = l3_top_y + l3_h

    # 从第二层底部画竖线到水平线
    h_line_y = l3_top + 0.3
    draw_line(ax, group['cx'], l2_bottom_y, group['cx'], h_line_y)

    for i, func in enumerate(funcs):
        bx = start_x + i * (l3_w + 0.3)
        by = l3_top_y
        cx = bx + l3_w / 2

        draw_box(ax, bx, by, l3_w, l3_h, func, fontsize=9, vertical=True, color='#FDFEFE')

        # 水平线到每个子功能
        draw_line(ax, group['cx'], h_line_y, cx, h_line_y)
        draw_line(ax, cx, h_line_y, cx, l3_top)

plt.tight_layout()
plt.savefig('system_structure_diagram.png', dpi=150, bbox_inches='tight',
            facecolor='white')
print("图片已保存为 system_structure_diagram.png")
