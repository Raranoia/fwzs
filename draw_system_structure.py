import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
import matplotlib.font_manager as fm

# 自动查找可用中文字体
zh_fonts = [f.name for f in fm.fontManager.ttflist if 'CJK' in f.name or 'Hei' in f.name or 'Song' in f.name or 'Ming' in f.name]
zh_font = zh_fonts[0] if zh_fonts else 'DejaVu Sans'

fig, ax = plt.subplots(figsize=(22, 14))
ax.set_xlim(0, 22)
ax.set_ylim(0, 14)
ax.axis('off')

def draw_box(ax, x, y, w, h, text, fontsize=10, vertical=False, color='#DDEEFF', edgecolor='#336699', lw=1.5):
    rect = mpatches.FancyBboxPatch((x - w/2, y - h/2), w, h,
                                    boxstyle="round,pad=0.05",
                                    facecolor=color, edgecolor=edgecolor, linewidth=lw)
    ax.add_patch(rect)
    if vertical:
        # 竖排文字：每个字换行
        vtext = '\n'.join(list(text))
        ax.text(x, y, vtext, ha='center', va='center', fontsize=fontsize,
                fontproperties=zh_font, linespacing=1.2)
    else:
        ax.text(x, y, text, ha='center', va='center', fontsize=fontsize,
                fontproperties=zh_font)

def draw_line(ax, x1, y1, x2, y2):
    ax.plot([x1, x2], [y1, y2], color='#336699', lw=1.2)

# ── 第一层：顶层 ──
top_x, top_y = 11, 13
draw_box(ax, top_x, top_y, 4.2, 0.7, '房屋租售平台系统', fontsize=13,
         color='#B8D4F0', edgecolor='#1A4A7A', lw=2.5)

# ── 第二层：三大角色 ──
L2 = [
    (4.5,  10.8, '用户功能'),
    (11.0, 10.8, '房东功能'),
    (17.5, 10.8, '管理员功能'),
]
for (x, y, label) in L2:
    draw_box(ax, x, y, 3.2, 0.65, label, fontsize=11,
             color='#C8E6C9', edgecolor='#2E7D32', lw=2.0)
    draw_line(ax, top_x, top_y - 0.35, x, y + 0.325)

# ── 第三层子功能 ──
user_funcs    = ['注册和登录', '个人信息管理', '房源列表与搜索', '看房预约', '房源收藏', '房源租赁与购买', '消息管理']
landlord_funcs= ['注册和登录', '个人信息管理', '房源发布', '房源管理', '预约管理', '房源业务管理', '消息管理']
admin_funcs   = ['登录', '个人信息管理', '房源审核', '用户管理', '数据分析', '消息管理']

def place_children(ax, parent_x, parent_y, funcs, box_w=1.35, box_h=2.2,
                   gap=0.22, y_level=7.5, color='#FFF9C4', edgecolor='#F57F17'):
    n = len(funcs)
    total_w = n * box_w + (n - 1) * gap
    start_x = parent_x - total_w / 2 + box_w / 2
    for i, label in enumerate(funcs):
        cx = start_x + i * (box_w + gap)
        cy = y_level
        draw_box(ax, cx, cy, box_w, box_h, label, fontsize=8.5,
                 vertical=True, color=color, edgecolor=edgecolor, lw=1.3)
        # 连线：从第二层底部 → 第三层顶部
        draw_line(ax, parent_x, parent_y - 0.325, cx, cy + box_h / 2)

place_children(ax, 4.5,  10.8, user_funcs,
               color='#FFF9C4', edgecolor='#F9A825')
place_children(ax, 11.0, 10.8, landlord_funcs,
               color='#FCE4EC', edgecolor='#C62828')
place_children(ax, 17.5, 10.8, admin_funcs,
               box_w=1.45, gap=0.25,
               color='#EDE7F6', edgecolor='#4527A0')

ax.set_title('房屋租售平台系统功能结构图', fontsize=16, fontproperties=zh_font,
             pad=10, color='#1A237E', fontweight='bold')

plt.tight_layout()
plt.savefig('system_structure.png', dpi=550, bbox_inches='tight')
print("图片已保存：system_structure.png")
plt.close()
