#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Generate 6 business-flow diagrams for the fwzs system.

Run:
    pip install matplotlib numpy
    python generate_flowcharts.py

Outputs six PNG files into the ``diagrams/`` directory:
    flow_login.png
    flow_publish.png
    flow_audit.png
    flow_appointment.png
    flow_favorite.png
    flow_order.png

All diagrams use a white background, 150 dpi and Chinese labels.
"""
from __future__ import annotations

import os
import subprocess

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib import font_manager
from matplotlib.patches import FancyBboxPatch, Polygon

# 10.5 pt == Chinese "五号字" (Word 5号字)
FONT_SIZE = 10.5

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
OUTPUT_DIR = os.path.join(BASE_DIR, "diagrams")


# --------------------------------------------------------------------------- #
# Font setup
# --------------------------------------------------------------------------- #
def _scan_system_chinese_fonts() -> list[str]:
    """Fallback: use ``fc-list :lang=zh`` to find extra fonts."""
    try:
        out = subprocess.check_output(
            ["fc-list", ":lang=zh", "file"], stderr=subprocess.DEVNULL
        ).decode("utf-8", "ignore")
    except (OSError, subprocess.CalledProcessError):
        return []
    paths: list[str] = []
    for line in out.splitlines():
        path = line.split(":", 1)[0].strip()
        if path and os.path.isfile(path):
            paths.append(path)
    return paths


def setup_font() -> str:
    """Pick the first available Chinese-capable sans font."""
    preferred = [
        "SimHei",
        "Microsoft YaHei",
        "Noto Sans CJK SC",
        "Source Han Sans SC",
        "WenQuanYi Zen Hei",
        "WenQuanYi Micro Hei",
        "AR PL UMing CN",
        "AR PL UKai CN",
    ]

    available = {f.name for f in font_manager.fontManager.ttflist}
    # Register any zh fonts we can find from fontconfig (in case matplotlib
    # didn't pick them up on first run).
    for path in _scan_system_chinese_fonts():
        try:
            font_manager.fontManager.addfont(path)
        except Exception:
            continue
    available = {f.name for f in font_manager.fontManager.ttflist}

    chosen = next((name for name in preferred if name in available), None)
    if chosen is None:
        # Last-resort: fall back to whatever zh font fontconfig knows about
        zh_paths = _scan_system_chinese_fonts()
        if zh_paths:
            try:
                chosen = font_manager.FontProperties(fname=zh_paths[0]).get_name()
            except Exception:
                chosen = "DejaVu Sans"
        else:
            chosen = "DejaVu Sans"

    plt.rcParams["font.sans-serif"] = [chosen] + list(
        plt.rcParams.get("font.sans-serif", [])
    )
    plt.rcParams["font.family"] = "sans-serif"
    plt.rcParams["axes.unicode_minus"] = False
    return chosen


# --------------------------------------------------------------------------- #
# Shape helpers
# --------------------------------------------------------------------------- #
# NOTE: (x, y) is always the CENTER of the shape.

def draw_rounded_rect(ax, x, y, w, h, text):
    """Rounded rectangle (start / end node)."""
    box = FancyBboxPatch(
        (x - w / 2, y - h / 2),
        w,
        h,
        boxstyle="round,pad=0.02,rounding_size=0.18",
        linewidth=1.2,
        edgecolor="black",
        facecolor="white",
    )
    ax.add_patch(box)
    ax.text(x, y, text, ha="center", va="center", fontsize=FONT_SIZE)


def draw_rect(ax, x, y, w, h, text):
    """Rectangle (processing step)."""
    box = FancyBboxPatch(
        (x - w / 2, y - h / 2),
        w,
        h,
        boxstyle="square,pad=0.0",
        linewidth=1.2,
        edgecolor="black",
        facecolor="white",
    )
    ax.add_patch(box)
    ax.text(x, y, text, ha="center", va="center", fontsize=FONT_SIZE)


def draw_diamond(ax, x, y, w, h, text):
    """Diamond (decision)."""
    points = [
        (x, y + h / 2),
        (x + w / 2, y),
        (x, y - h / 2),
        (x - w / 2, y),
    ]
    poly = Polygon(
        points,
        closed=True,
        linewidth=1.2,
        edgecolor="black",
        facecolor="white",
    )
    ax.add_patch(poly)
    ax.text(x, y, text, ha="center", va="center", fontsize=FONT_SIZE)


def draw_arrow(ax, start, end):
    """Straight arrow from ``start`` to ``end`` (head at ``end``)."""
    ax.annotate(
        "",
        xy=end,
        xytext=start,
        arrowprops=dict(
            arrowstyle="->",
            color="black",
            lw=1.2,
            shrinkA=0,
            shrinkB=0,
        ),
    )


def draw_arrow_label(ax, start, end, label, label_offset=(0.15, 0.15)):
    """Straight arrow with a label (e.g. Y / N) near its midpoint.

    ``label_offset`` is expressed in the same axis units as ``start`` / ``end``
    (inches in these diagrams).
    """
    draw_arrow(ax, start, end)
    mx = (start[0] + end[0]) / 2 + label_offset[0]
    my = (start[1] + end[1]) / 2 + label_offset[1]
    ax.text(mx, my, label, ha="center", va="center", fontsize=FONT_SIZE)


def draw_polyline(ax, points, label=None, label_anchor=None, label_offset=(0.0, 0.0)):
    """Draw an orthogonal polyline whose last segment carries an arrowhead."""
    if len(points) < 2:
        return
    for i in range(len(points) - 2):
        ax.plot(
            [points[i][0], points[i + 1][0]],
            [points[i][1], points[i + 1][1]],
            color="black",
            lw=1.2,
        )
    ax.annotate(
        "",
        xy=points[-1],
        xytext=points[-2],
        arrowprops=dict(
            arrowstyle="->",
            color="black",
            lw=1.2,
            shrinkA=0,
            shrinkB=0,
        ),
    )
    if label and label_anchor is not None:
        ax.text(
            label_anchor[0] + label_offset[0],
            label_anchor[1] + label_offset[1],
            label,
            ha="center",
            va="center",
            fontsize=FONT_SIZE,
        )


# --------------------------------------------------------------------------- #
# Figure helpers
# --------------------------------------------------------------------------- #
def new_figure(width_in: float, height_in: float):
    fig, ax = plt.subplots(figsize=(width_in, height_in))
    ax.set_xlim(0, width_in)
    ax.set_ylim(0, height_in)
    ax.set_aspect("equal")
    ax.axis("off")
    ax.set_facecolor("white")
    fig.patch.set_facecolor("white")
    return fig, ax


def save_figure(fig, filename: str) -> str:
    os.makedirs(OUTPUT_DIR, exist_ok=True)
    path = os.path.join(OUTPUT_DIR, filename)
    fig.savefig(
        path,
        dpi=150,
        bbox_inches="tight",
        facecolor="white",
        pad_inches=0.08,
    )
    plt.close(fig)
    return path


def add_title(ax, text):
    ax.set_title(text, fontsize=FONT_SIZE, pad=6)


# --------------------------------------------------------------------------- #
# 图 5-1 登录流程图
# --------------------------------------------------------------------------- #
def flow_login():
    W, H = 8.27, 5.85
    fig, ax = new_figure(W, H)
    add_title(ax, "图 5-1 登录流程图")

    x_main = 2.5
    x_side = 5.8

    # Main column (top -> bottom)
    draw_rounded_rect(ax, x_main, 5.50, 1.6, 0.45, "开始")
    draw_rect(ax, x_main, 4.60, 3.0, 0.45, "输入用户名、密码、验证码")
    draw_diamond(ax, x_main, 3.65, 2.6, 0.80, "验证码是否正确")
    draw_diamond(ax, x_main, 2.45, 2.2, 0.80, "密码验证")
    draw_rect(ax, x_main, 1.55, 2.8, 0.45, "生成Token，登录成功")
    draw_rect(ax, x_main, 0.90, 2.0, 0.45, "进入系统首页")
    draw_rounded_rect(ax, x_main, 0.30, 1.6, 0.45, "结束")

    # Side rects
    draw_rect(ax, x_side, 3.65, 2.4, 0.45, '提示"验证码错误"')
    draw_rect(ax, x_side, 2.45, 2.8, 0.45, '提示"用户名或密码错误"')

    # Main-chain arrows
    draw_arrow(ax, (x_main, 5.275), (x_main, 4.825))           # n1 -> n2
    draw_arrow(ax, (x_main, 4.375), (x_main, 4.050))           # n2 -> n3 (top)
    draw_arrow_label(ax, (x_main, 3.250), (x_main, 2.850),     # n3 -> n4
                     "Y", label_offset=(0.20, 0.0))
    draw_arrow_label(ax, (x_main, 2.050), (x_main, 1.775),     # n4 -> n5
                     "Y", label_offset=(0.20, 0.0))
    draw_arrow(ax, (x_main, 1.325), (x_main, 1.125))           # n5 -> n6
    draw_arrow(ax, (x_main, 0.675), (x_main, 0.525))           # n6 -> n7

    # N branches
    draw_arrow_label(ax, (x_main + 1.3, 3.65), (x_side - 1.2, 3.65),
                     "N", label_offset=(0.0, 0.22))
    draw_arrow_label(ax, (x_main + 1.1, 2.45), (x_side - 1.4, 2.45),
                     "N", label_offset=(0.0, 0.22))

    # Return loops back into n2
    n2_right = x_main + 1.5  # rect width 3.0
    draw_polyline(ax, [
        (x_side + 1.2, 3.65),
        (7.55, 3.65),
        (7.55, 4.72),
        (n2_right, 4.72),
    ])
    draw_polyline(ax, [
        (x_side + 1.4, 2.45),
        (7.95, 2.45),
        (7.95, 4.48),
        (n2_right, 4.48),
    ])

    save_figure(fig, "flow_login.png")


# --------------------------------------------------------------------------- #
# 图 5-2 房源发布流程图
# --------------------------------------------------------------------------- #
def flow_publish():
    W, H = 5.85, 7.5
    fig, ax = new_figure(W, H)
    add_title(ax, "图 5-2 房源发布流程图")

    x_main = 2.0
    x_side = 4.5

    draw_rounded_rect(ax, x_main, 7.10, 1.6, 0.45, "开始")
    draw_rect(ax, x_main, 6.40, 2.6, 0.45, "房东登录系统")
    draw_rect(ax, x_main, 5.70, 2.6, 0.45, "填写房源信息")
    draw_rect(ax, x_main, 5.00, 2.6, 0.45, "上传房源图片")
    draw_diamond(ax, x_main, 4.15, 2.6, 0.80, "信息是否完整")
    draw_rect(ax, x_main, 3.15, 2.4, 0.45, "提交发布")
    draw_rect(ax, x_main, 2.40, 3.2, 0.45, '系统设置状态为"待审核"')
    draw_rect(ax, x_main, 1.65, 2.8, 0.45, "等待管理员审核")
    draw_rounded_rect(ax, x_main, 0.40, 1.6, 0.45, "结束")

    # Side rect for N loop
    # (we merely draw the return path, per task spec the N branch goes straight
    # back to step 3 without extra text)

    # Arrows down
    draw_arrow(ax, (x_main, 6.875), (x_main, 6.625))   # n1 -> n2
    draw_arrow(ax, (x_main, 6.175), (x_main, 5.925))   # n2 -> n3
    draw_arrow(ax, (x_main, 5.475), (x_main, 5.225))   # n3 -> n4
    draw_arrow(ax, (x_main, 4.775), (x_main, 4.550))   # n4 -> diamond top
    draw_arrow_label(ax, (x_main, 3.750), (x_main, 3.375),
                     "Y", label_offset=(0.22, 0.0))    # diamond -> n6
    draw_arrow(ax, (x_main, 2.925), (x_main, 2.625))   # n6 -> n7
    draw_arrow(ax, (x_main, 2.175), (x_main, 1.875))   # n7 -> n8
    draw_arrow(ax, (x_main, 1.425), (x_main, 0.625))   # n8 -> 结束

    # N loop from diamond right -> back to "填写房源信息"
    draw_polyline(ax, [
        (x_main + 1.3, 4.15),          # diamond right
        (x_side + 0.15, 4.15),
        (x_side + 0.15, 5.70),
        (x_main + 1.3, 5.70),          # n3 right edge
    ])
    # "N" label near first segment
    ax.text((x_main + 1.3 + x_side + 0.15) / 2, 4.15 + 0.22, "N",
            ha="center", va="center", fontsize=FONT_SIZE)

    save_figure(fig, "flow_publish.png")


# --------------------------------------------------------------------------- #
# 图 5-3 房源审核流程图
# --------------------------------------------------------------------------- #
def flow_audit():
    W, H = 8.27, 5.85
    fig, ax = new_figure(W, H)
    add_title(ax, "图 5-3 房源审核流程图")

    x_main = 4.15

    # Main column
    draw_rounded_rect(ax, x_main, 5.50, 1.6, 0.45, "开始")
    draw_rect(ax, x_main, 4.75, 2.6, 0.45, "管理员登录系统")
    draw_rect(ax, x_main, 4.05, 3.0, 0.45, "查看待审核房源列表")
    draw_rect(ax, x_main, 3.35, 2.8, 0.45, "选择房源查看详情")
    draw_diamond(ax, x_main, 2.50, 2.8, 0.85, "是否通过审核")

    # Y branch (left)
    x_left = 2.0
    draw_rect(ax, x_left, 1.60, 2.6, 0.45, '房源状态设为"已上架"')
    draw_rect(ax, x_left, 0.95, 3.4, 0.45, "发送审核通过消息给房东")

    # N branch (right)
    x_right = 6.30
    draw_rect(ax, x_right, 1.95, 2.4, 0.45, "输入驳回原因")
    draw_rect(ax, x_right, 1.30, 2.6, 0.45, '房源状态设为"已下架"')
    draw_rect(ax, x_right, 0.65, 3.6, 0.45, "发送审核未通过消息给房东")

    # End
    draw_rounded_rect(ax, x_main, 0.20, 1.6, 0.45, "结束")

    # Main arrows
    draw_arrow(ax, (x_main, 5.275), (x_main, 4.975))
    draw_arrow(ax, (x_main, 4.525), (x_main, 4.275))
    draw_arrow(ax, (x_main, 3.825), (x_main, 3.575))
    draw_arrow(ax, (x_main, 3.125), (x_main, 2.925))  # -> diamond top

    # Diamond branches
    # Y left: diamond left tip (2.75, 2.50) -> (x_left, 2.50) -> down to 1.825
    draw_polyline(ax, [
        (x_main - 1.4, 2.50),   # diamond left tip
        (x_left, 2.50),
        (x_left, 1.825),        # top of first Y rect
    ])
    ax.text(x_main - 1.4 - 0.35, 2.50 + 0.20, "Y",
            ha="center", va="center", fontsize=FONT_SIZE)

    # N right: diamond right tip (5.55, 2.50) -> (x_right, 2.50) -> down to 2.175
    draw_polyline(ax, [
        (x_main + 1.4, 2.50),
        (x_right, 2.50),
        (x_right, 2.175),
    ])
    ax.text(x_main + 1.4 + 0.35, 2.50 + 0.20, "N",
            ha="center", va="center", fontsize=FONT_SIZE)

    # Y chain down
    draw_arrow(ax, (x_left, 1.375), (x_left, 1.175))
    # N chain down
    draw_arrow(ax, (x_right, 1.725), (x_right, 1.525))
    draw_arrow(ax, (x_right, 1.075), (x_right, 0.875))

    # Merge to 结束
    # Y: from x_left bottom (2.0, 0.725) -> down/right to end left edge
    draw_polyline(ax, [
        (x_left, 0.725),
        (x_left, 0.20),
        (x_main - 0.80, 0.20),          # end left edge
    ])
    # N: from x_right bottom (6.30, 0.425) -> down/left to end right edge
    draw_polyline(ax, [
        (x_right, 0.425),
        (x_right, 0.20),
        (x_main + 0.80, 0.20),
    ])

    save_figure(fig, "flow_audit.png")


# --------------------------------------------------------------------------- #
# 图 5-4 房源预约流程图
# --------------------------------------------------------------------------- #
def flow_appointment():
    W, H = 5.85, 8.27
    fig, ax = new_figure(W, H)
    add_title(ax, "图 5-4 房源预约流程图")

    x_main = 2.0

    # Main chain
    draw_rounded_rect(ax, x_main, 7.95, 1.6, 0.45, "开始")
    draw_rect(ax, x_main, 7.30, 2.6, 0.45, "用户登录系统")
    draw_rect(ax, x_main, 6.60, 2.6, 0.45, "浏览房源列表")
    draw_rect(ax, x_main, 5.90, 3.2, 0.45, "选择房源，输入预约时间")
    draw_diamond(ax, x_main, 5.05, 2.8, 0.80, "是否存在重复预约")
    draw_rect(ax, x_main, 4.15, 2.6, 0.45, "创建预约记录")
    draw_rect(ax, x_main, 3.45, 3.2, 0.45, "发送预约消息通知房东")
    draw_diamond(ax, x_main, 2.65, 2.6, 0.80, "房东是否接受")

    # Y branch (left) - status set to "已接受"，加入收藏 + 通知用户
    x_left = 0.95
    draw_rect(ax, x_left, 1.70, 1.85, 0.70,
              '预约状态设为"已接受"\n房源加入用户收藏')
    draw_rect(ax, x_left, 1.00, 1.85, 0.45, "通知用户")

    # N branch (right) - 拒绝 + 通知
    x_right = 3.10
    draw_rect(ax, x_right, 1.70, 1.85, 0.45, '预约状态设为"已拒绝"')
    draw_rect(ax, x_right, 1.00, 1.85, 0.45, "通知用户")

    # Step-5 Y branch - 提示已有预约记录 (far right)
    x_farright = 4.70
    draw_rect(ax, x_farright, 5.05, 2.1, 0.45, '提示"已有预约记录"')

    draw_rounded_rect(ax, x_main, 0.30, 1.6, 0.45, "结束")

    # Main-chain arrows
    draw_arrow(ax, (x_main, 7.725), (x_main, 7.525))        # 1->2
    draw_arrow(ax, (x_main, 7.075), (x_main, 6.825))        # 2->3
    draw_arrow(ax, (x_main, 6.375), (x_main, 6.125))        # 3->4
    draw_arrow(ax, (x_main, 5.675), (x_main, 5.450))        # 4->diamond5
    draw_arrow_label(ax, (x_main, 4.650), (x_main, 4.375),  # diamond5 N -> 6
                     "N", label_offset=(0.22, 0.0))
    draw_arrow(ax, (x_main, 3.925), (x_main, 3.675))        # 6->7
    draw_arrow(ax, (x_main, 3.225), (x_main, 3.050))        # 7->diamond8

    # diamond-5 Y -> side rect
    draw_arrow_label(ax,
                     (x_main + 1.4, 5.05),
                     (x_farright - 1.05, 5.05),
                     "Y", label_offset=(0.0, 0.22))

    # diamond-8 branches
    # Y -> left
    draw_polyline(ax, [
        (x_main - 1.3, 2.65),           # diamond left tip
        (x_left, 2.65),
        (x_left, 2.05),                 # top of 8a1
    ])
    ax.text(x_main - 1.3 - 0.30, 2.65 + 0.22, "Y",
            ha="center", va="center", fontsize=FONT_SIZE)

    # N -> right
    draw_polyline(ax, [
        (x_main + 1.3, 2.65),
        (x_right, 2.65),
        (x_right, 1.925),
    ])
    ax.text(x_main + 1.3 + 0.30, 2.65 + 0.22, "N",
            ha="center", va="center", fontsize=FONT_SIZE)

    # Within branches: 通知用户 below status-setting rect
    draw_arrow(ax, (x_left, 1.35), (x_left, 1.225))
    draw_arrow(ax, (x_right, 1.475), (x_right, 1.225))

    # Merge all three paths into 结束
    # Y branch bottom: (x_left, 0.775) -> down+right to end left edge
    draw_polyline(ax, [
        (x_left, 0.775),
        (x_left, 0.30),
        (x_main - 0.80, 0.30),
    ])
    # N branch bottom: (x_right, 0.775) -> down+left to end right edge
    draw_polyline(ax, [
        (x_right, 0.775),
        (x_right, 0.30),
        (x_main + 0.80, 0.30),
    ])
    # Step-5 Y rect -> far-right vertical down to end
    draw_polyline(ax, [
        (x_farright + 1.05, 5.05),      # right edge of step-5 Y rect
        (5.75, 5.05),
        (5.75, 0.30),
        (x_main + 0.80, 0.30),
    ])

    save_figure(fig, "flow_appointment.png")


# --------------------------------------------------------------------------- #
# 图 5-5 房源收藏流程图
# --------------------------------------------------------------------------- #
def flow_favorite():
    W, H = 5.85, 6.80
    fig, ax = new_figure(W, H)
    add_title(ax, "图 5-5 房源收藏流程图")

    x_main = 1.85
    x_side = 4.45

    draw_rounded_rect(ax, x_main, 6.45, 1.6, 0.45, "开始")
    draw_rect(ax, x_main, 5.75, 2.4, 0.45, "用户登录系统")
    draw_rect(ax, x_main, 5.05, 2.0, 0.45, "浏览房源")
    draw_rect(ax, x_main, 4.35, 2.4, 0.45, "点击收藏按钮")
    draw_diamond(ax, x_main, 3.45, 2.4, 0.80, "是否已收藏该房源")
    draw_rect(ax, x_main, 2.50, 2.4, 0.45, "添加收藏记录")
    draw_rect(ax, x_main, 1.85, 2.0, 0.45, "收藏成功")
    draw_rounded_rect(ax, x_main, 0.50, 1.6, 0.45, "结束")

    # Side rect (Y branch)
    draw_rect(ax, x_side, 3.45, 2.0, 0.45, '提示"已在收藏中"')

    # Main arrows
    draw_arrow(ax, (x_main, 6.225), (x_main, 5.975))
    draw_arrow(ax, (x_main, 5.525), (x_main, 5.275))
    draw_arrow(ax, (x_main, 4.825), (x_main, 4.575))
    draw_arrow(ax, (x_main, 4.125), (x_main, 3.850))
    draw_arrow_label(ax, (x_main, 3.050), (x_main, 2.725),
                     "N", label_offset=(0.22, 0.0))
    draw_arrow(ax, (x_main, 2.275), (x_main, 2.075))
    draw_arrow(ax, (x_main, 1.625), (x_main, 0.725))

    # Y side branch
    draw_arrow_label(ax, (x_main + 1.2, 3.45), (x_side - 1.0, 3.45),
                     "Y", label_offset=(0.0, 0.22))

    # Side rect -> 结束
    draw_polyline(ax, [
        (x_side + 1.0, 3.45),    # side rect right edge
        (5.70, 3.45),
        (5.70, 0.50),
        (x_main + 0.80, 0.50),   # 结束 right edge
    ])

    save_figure(fig, "flow_favorite.png")


# --------------------------------------------------------------------------- #
# 图 5-6 房源租赁或购买流程图
# --------------------------------------------------------------------------- #
def flow_order():
    W, H = 5.85, 9.80
    fig, ax = new_figure(W, H)
    add_title(ax, "图 5-6 房源租赁或购买流程图")

    x_main = 2.2
    rh = 0.40   # rect / rounded height
    dh = 0.80   # diamond height

    # Systematic y positions (center-to-center spacing >= halfsums + gap)
    y1 = 9.35                 # 开始           (rounded)
    y2 = y1 - 0.55            # 用户登录系统
    y3 = y2 - 0.55            # 浏览房源，选择租赁或购买
    y4 = y3 - 0.80            # <是否为自己的房源> (diamond)
    y5 = y4 - 0.80            # 创建订单
    y6 = y5 - 0.55            # 系统生成合同草稿
    y7 = y6 - 0.55            # 通知双方（房东和用户）
    y8 = y7 - 0.55            # 双方编辑合同信息
    y9 = y8 - 0.80            # <双方是否都已编辑完成> (diamond)
    y10 = y9 - 0.80           # 确认合同签署
    y11 = y10 - 0.55          # 更新订单金额和支付状态
    y12 = y11 - 0.55          # 更新房源状态为"已租/已售"
    y13 = y12 - 0.55          # 生成合同
    y14 = y13 - 0.55          # 通知双方交易完成
    y15 = y14 - 0.55          # 结束 (rounded)

    # Main chain
    draw_rounded_rect(ax, x_main, y1, 1.6, rh, "开始")
    draw_rect(ax, x_main, y2, 2.4, rh, "用户登录系统")
    draw_rect(ax, x_main, y3, 3.2, rh, "浏览房源，选择租赁或购买")
    draw_diamond(ax, x_main, y4, 2.4, dh, "是否为自己的房源")
    draw_rect(ax, x_main, y5, 2.0, rh, "创建订单")
    draw_rect(ax, x_main, y6, 2.6, rh, "系统生成合同草稿")
    draw_rect(ax, x_main, y7, 3.0, rh, "通知双方（房东和用户）")
    draw_rect(ax, x_main, y8, 2.8, rh, "双方编辑合同信息")
    draw_diamond(ax, x_main, y9, 3.0, dh, "双方是否都已编辑完成")
    draw_rect(ax, x_main, y10, 2.4, rh, "确认合同签署")
    draw_rect(ax, x_main, y11, 3.2, rh, "更新订单金额和支付状态")
    draw_rect(ax, x_main, y12, 3.4, rh, '更新房源状态为"已租/已售"')
    draw_rect(ax, x_main, y13, 2.0, rh, "生成合同")
    draw_rect(ax, x_main, y14, 3.0, rh, "通知双方交易完成")
    draw_rounded_rect(ax, x_main, y15, 1.6, rh, "结束")

    # Y side rect for "是否为自己的房源"
    x_farright = 4.65
    draw_rect(ax, x_farright, y4, 2.2, 0.70,
              '提示"不能操作\n自己的房源"')

    # Vertical main-chain arrows between every consecutive pair
    def arr(a, b):
        draw_arrow(ax, (x_main, a), (x_main, b))

    # For each pair, compute bottom of upper and top of lower node.
    # Rect bottom = y - rh/2; rect top = y + rh/2
    # Diamond bottom = y - dh/2; Diamond top = y + dh/2
    pairs = [
        (y1 - rh / 2, y2 + rh / 2),   # 1 -> 2
        (y2 - rh / 2, y3 + rh / 2),   # 2 -> 3
        (y3 - rh / 2, y4 + dh / 2),   # 3 -> diamond 4 top
        (y4 - dh / 2, y5 + rh / 2),   # diamond 4 -> 5  (N label)
        (y5 - rh / 2, y6 + rh / 2),   # 5 -> 6
        (y6 - rh / 2, y7 + rh / 2),   # 6 -> 7
        (y7 - rh / 2, y8 + rh / 2),   # 7 -> 8
        (y8 - rh / 2, y9 + dh / 2),   # 8 -> diamond 9 top
        (y9 - dh / 2, y10 + rh / 2),  # diamond 9 -> 10 (Y label)
        (y10 - rh / 2, y11 + rh / 2), # 10 -> 11
        (y11 - rh / 2, y12 + rh / 2), # 11 -> 12
        (y12 - rh / 2, y13 + rh / 2), # 12 -> 13
        (y13 - rh / 2, y14 + rh / 2), # 13 -> 14
        (y14 - rh / 2, y15 + rh / 2), # 14 -> 结束
    ]
    for a, b in pairs:
        arr(a, b)

    # "N" label on diamond 4 -> 5 (forward / down branch)
    ax.text(x_main + 0.22, (y4 - dh / 2 + y5 + rh / 2) / 2, "N",
            ha="center", va="center", fontsize=FONT_SIZE)
    # "Y" label on diamond 9 -> 10 (forward / down branch)
    ax.text(x_main + 0.22, (y9 - dh / 2 + y10 + rh / 2) / 2, "Y",
            ha="center", va="center", fontsize=FONT_SIZE)

    # 是否为自己的房源 -> Y -> 提示
    draw_arrow_label(ax,
                     (x_main + 1.2, y4),
                     (x_farright - 1.10, y4),
                     "Y", label_offset=(0.0, 0.28))
    # 提示 -> 结束 (far-right vertical)
    draw_polyline(ax, [
        (x_farright + 1.10, y4),
        (5.75, y4),
        (5.75, y15),
        (x_main + 0.80, y15),     # 结束 right edge
    ])

    # 双方是否都已编辑完成 -> N -> loop back to step 8
    draw_polyline(ax, [
        (x_main + 1.5, y9),
        (x_main + 2.10, y9),
        (x_main + 2.10, y8),
        (x_main + 1.4, y8),      # step-8 right edge (rect w=2.8 -> half=1.4)
    ])
    ax.text(x_main + 1.5 + 0.32, y9 + 0.22, "N",
            ha="center", va="center", fontsize=FONT_SIZE)

    save_figure(fig, "flow_order.png")


# --------------------------------------------------------------------------- #
# Driver
# --------------------------------------------------------------------------- #
def main():
    chosen_font = setup_font()
    print(f"Using font: {chosen_font}")
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    charts = [
        flow_login,
        flow_publish,
        flow_audit,
        flow_appointment,
        flow_favorite,
        flow_order,
    ]
    for fn in charts:
        fn()
        print(f"  generated {fn.__name__}")

    print(f"All diagrams saved to: {OUTPUT_DIR}")


if __name__ == "__main__":
    main()
