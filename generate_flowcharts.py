"""生成房屋租售系统（Raranoia/fwzs）六张流程图。

依赖：matplotlib、numpy。运行方式：python generate_flowcharts.py
所有 PNG 输出到 ./diagrams/ 目录，dpi=150，背景白色，字号约 10.5pt（Word 5号）。
图片尺寸不超过 A4 一半（约 210mm × 148mm，即 8.27 × 5.83 英寸）。
"""

from __future__ import annotations

import os

import matplotlib
matplotlib.use("Agg")

import matplotlib.font_manager as fm
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, Polygon


# --------------------------------------------------------------------------- #
# 字体配置：优先黑体 SimHei，找不到则回退到其它可用中文字体。
# --------------------------------------------------------------------------- #
def _configure_chinese_font() -> str:
    preferred = [
        "SimHei",
        "Microsoft YaHei",
        "Noto Sans CJK SC",
        "Noto Sans CJK",
        "WenQuanYi Zen Hei",
        "WenQuanYi Micro Hei",
        "Source Han Sans SC",
        "Source Han Sans CN",
        "PingFang SC",
        "Heiti SC",
        "Arial Unicode MS",
    ]
    available = {f.name for f in fm.fontManager.ttflist}
    chosen = next((name for name in preferred if name in available), None)
    if chosen is None:
        chosen = "DejaVu Sans"
    plt.rcParams["font.sans-serif"] = [chosen] + plt.rcParams.get(
        "font.sans-serif", []
    )
    plt.rcParams["font.family"] = "sans-serif"
    plt.rcParams["axes.unicode_minus"] = False
    plt.rcParams["font.size"] = 10.5
    return chosen


FONT_NAME = _configure_chinese_font()


# --------------------------------------------------------------------------- #
# 样式与通用绘制工具
# --------------------------------------------------------------------------- #
NODE_EDGE = "#1f3b7a"
NODE_FACE = "#eaf0fb"
ARROW_COLOR = "#333333"
TEXT_COLOR = "#1a1a1a"
DEFAULT_FONTSIZE = 10.5


def _add_text(ax, x: float, y: float, text: str, fontsize: float) -> None:
    ax.text(
        x,
        y,
        text,
        ha="center",
        va="center",
        fontsize=fontsize,
        color=TEXT_COLOR,
    )


def draw_rounded_rect(ax, x, y, w, h, text, fontsize=DEFAULT_FONTSIZE):
    """开始/结束节点（圆角矩形）。(x, y) 为中心。"""
    patch = FancyBboxPatch(
        (x - w / 2, y - h / 2),
        w,
        h,
        boxstyle="round,pad=0.02,rounding_size=0.22",
        linewidth=1.2,
        edgecolor=NODE_EDGE,
        facecolor=NODE_FACE,
    )
    ax.add_patch(patch)
    _add_text(ax, x, y, text, fontsize)


def draw_rect(ax, x, y, w, h, text, fontsize=DEFAULT_FONTSIZE):
    """处理步骤（矩形）。(x, y) 为中心。"""
    patch = FancyBboxPatch(
        (x - w / 2, y - h / 2),
        w,
        h,
        boxstyle="round,pad=0.0,rounding_size=0.0",
        linewidth=1.2,
        edgecolor=NODE_EDGE,
        facecolor=NODE_FACE,
    )
    ax.add_patch(patch)
    _add_text(ax, x, y, text, fontsize)


def draw_diamond(ax, x, y, w, h, text, fontsize=DEFAULT_FONTSIZE):
    """判断节点（菱形）。(x, y) 为中心。"""
    pts = [(x, y + h / 2), (x + w / 2, y), (x, y - h / 2), (x - w / 2, y)]
    poly = Polygon(
        pts,
        closed=True,
        linewidth=1.2,
        edgecolor=NODE_EDGE,
        facecolor=NODE_FACE,
    )
    ax.add_patch(poly)
    _add_text(ax, x, y, text, fontsize)


def draw_arrow(ax, start, end):
    """从 start 到 end 的直线箭头。"""
    ax.annotate(
        "",
        xy=end,
        xytext=start,
        arrowprops=dict(
            arrowstyle="-|>",
            color=ARROW_COLOR,
            lw=1.1,
            shrinkA=0,
            shrinkB=0,
            mutation_scale=11,
        ),
    )


def draw_line(ax, points):
    """按顺序连接一系列点，不画箭头，用于折线走道。"""
    xs = [p[0] for p in points]
    ys = [p[1] for p in points]
    ax.plot(xs, ys, color=ARROW_COLOR, lw=1.1, solid_capstyle="butt")


def draw_polyline_arrow(ax, points):
    """从 points[0] 到 points[-1] 的折线，末段带箭头。"""
    if len(points) < 2:
        return
    if len(points) > 2:
        draw_line(ax, points[:-1])
    draw_arrow(ax, points[-2], points[-1])


def draw_label(ax, x, y, label):
    """Y/N 分支标签。白底无边，避免压到箭头线。"""
    ax.text(
        x,
        y,
        label,
        ha="center",
        va="center",
        fontsize=DEFAULT_FONTSIZE,
        color=TEXT_COLOR,
        bbox=dict(boxstyle="round,pad=0.12", fc="white", ec="none"),
    )


# 坐标辅助
def top(cx, cy, h):
    return (cx, cy + h / 2)


def bottom(cx, cy, h):
    return (cx, cy - h / 2)


def left(cx, cy, w):
    return (cx - w / 2, cy)


def right(cx, cy, w):
    return (cx + w / 2, cy)


def _new_figure(width_in=8.27, height_in=5.83):
    fig, ax = plt.subplots(figsize=(width_in, height_in), dpi=150)
    ax.set_axis_off()
    ax.set_aspect("equal")
    fig.patch.set_facecolor("white")
    ax.set_facecolor("white")
    return fig, ax


def _finalize(fig, ax, xlim, ylim, title, out_path):
    ax.set_xlim(*xlim)
    ax.set_ylim(*ylim)
    ax.set_title(title, fontsize=11.5, pad=4)
    fig.tight_layout(pad=0.3)
    fig.savefig(out_path, dpi=150, facecolor="white", bbox_inches="tight")
    plt.close(fig)


# --------------------------------------------------------------------------- #
# 图 5-1 登录流程图
# --------------------------------------------------------------------------- #
def build_login(out_path: str) -> None:
    fig, ax = _new_figure()

    NW, NH = 3.2, 0.8
    DW, DH = 3.2, 1.1

    xL, xR = 3.2, 8.6
    ys = [6.6, 5.4, 4.0, 2.4, 1.2, 0.1, -1.0]
    draw_rounded_rect(ax, xL, ys[0], NW, NH, "开始")
    draw_rect(ax, xL, ys[1], NW, NH, "输入用户名、密码、验证码")
    draw_diamond(ax, xL, ys[2], DW, DH, "验证码是否正确")
    draw_diamond(ax, xL, ys[3], DW, DH, "密码验证")
    draw_rect(ax, xL, ys[4], NW, NH, "生成 Token，登录成功")
    draw_rect(ax, xL, ys[5], NW, NH, "进入系统首页")
    draw_rounded_rect(ax, xL, ys[6], NW, NH, "结束")

    # 右列错误提示
    draw_rect(ax, xR, ys[2], NW, NH, "提示：验证码错误")
    draw_rect(ax, xR, ys[3], NW, NH, "提示：用户名或密码错误")

    # 主流程箭头
    draw_arrow(ax, bottom(xL, ys[0], NH), top(xL, ys[1], NH))
    draw_arrow(ax, bottom(xL, ys[1], NH), (xL, ys[2] + DH / 2))

    # 菱形 Y -> 下一步
    draw_arrow(ax, (xL, ys[2] - DH / 2), (xL, ys[3] + DH / 2))
    draw_label(ax, xL + 0.22, (ys[2] - DH / 2 + ys[3] + DH / 2) / 2, "Y")

    draw_arrow(ax, (xL, ys[3] - DH / 2), top(xL, ys[4], NH))
    draw_label(ax, xL + 0.22, (ys[3] - DH / 2 + ys[4] + NH / 2) / 2, "Y")

    draw_arrow(ax, bottom(xL, ys[4], NH), top(xL, ys[5], NH))
    draw_arrow(ax, bottom(xL, ys[5], NH), top(xL, ys[6], NH))

    # 验证码 N -> 右侧 -> 回到 输入
    draw_arrow(ax, (xL + DW / 2, ys[2]), (xR - NW / 2, ys[2]))
    draw_label(ax, (xL + DW / 2 + xR - NW / 2) / 2, ys[2] + 0.25, "N")
    draw_polyline_arrow(
        ax,
        [
            (xR + NW / 2, ys[2]),
            (xR + NW / 2 + 0.4, ys[2]),
            (xR + NW / 2 + 0.4, ys[1]),
            right(xL, ys[1], NW),
        ],
    )

    # 密码 N -> 右侧 -> 回到 输入
    draw_arrow(ax, (xL + DW / 2, ys[3]), (xR - NW / 2, ys[3]))
    draw_label(ax, (xL + DW / 2 + xR - NW / 2) / 2, ys[3] + 0.25, "N")
    draw_polyline_arrow(
        ax,
        [
            (xR + NW / 2, ys[3]),
            (xR + NW / 2 + 0.4, ys[3]),
            (xR + NW / 2 + 0.4, ys[1] - 0.15),
            right(xL, ys[1] - 0.15, NW),
        ],
    )

    _finalize(fig, ax, (0.8, 11.0), (-1.8, 7.3), "图 5-1 登录流程图", out_path)


# --------------------------------------------------------------------------- #
# 图 5-2 房源发布流程图
# --------------------------------------------------------------------------- #
def build_publish(out_path: str) -> None:
    fig, ax = _new_figure()

    NW, NH = 3.4, 0.8
    DW, DH = 3.6, 1.15

    xL = 3.6
    xR = 8.4  # N 分支回流走道
    y = [7.6, 6.6, 5.35, 4.05, 2.75, 1.45, 0.25, -0.85, -1.95]

    draw_rounded_rect(ax, xL, y[0], NW, NH, "开始")
    draw_rect(ax, xL, y[1], NW, NH, "房东登录系统")
    draw_rect(ax, xL, y[2], NW + 0.6, NH + 0.3, "填写房源信息\n（标题、类型、地址、价格等）")
    draw_rect(ax, xL, y[3], NW, NH, "上传房源图片")
    draw_diamond(ax, xL, y[4], DW, DH, "信息是否完整")
    draw_rect(ax, xL, y[5], NW, NH, "提交发布")
    draw_rect(ax, xL, y[6], NW + 0.4, NH, "系统设置状态为“待审核”")
    draw_rect(ax, xL, y[7], NW, NH, "等待管理员审核")
    draw_rounded_rect(ax, xL, y[8], NW, NH, "结束")

    # 主线箭头
    draw_arrow(ax, bottom(xL, y[0], NH), top(xL, y[1], NH))
    draw_arrow(ax, bottom(xL, y[1], NH), top(xL, y[2], NH + 0.3))
    draw_arrow(ax, bottom(xL, y[2], NH + 0.3), top(xL, y[3], NH))
    draw_arrow(ax, bottom(xL, y[3], NH), (xL, y[4] + DH / 2))
    draw_arrow(ax, (xL, y[4] - DH / 2), top(xL, y[5], NH))
    draw_label(ax, xL + 0.22, (y[4] - DH / 2 + y[5] + NH / 2) / 2, "Y")
    draw_arrow(ax, bottom(xL, y[5], NH), top(xL, y[6], NH))
    draw_arrow(ax, bottom(xL, y[6], NH), top(xL, y[7], NH))
    draw_arrow(ax, bottom(xL, y[7], NH), top(xL, y[8], NH))

    # N 分支：菱形右 -> 右走道 -> 回到 填写房源信息
    draw_polyline_arrow(
        ax,
        [
            (xL + DW / 2, y[4]),
            (xR, y[4]),
            (xR, y[2]),
            (xL + (NW + 0.6) / 2, y[2]),
        ],
    )
    draw_label(ax, (xL + DW / 2 + xR) / 2, y[4] + 0.22, "N")

    _finalize(fig, ax, (0.8, 10.8), (-2.7, 8.3), "图 5-2 房源发布流程图", out_path)


# --------------------------------------------------------------------------- #
# 图 5-3 房源审核流程图
# --------------------------------------------------------------------------- #
def build_audit(out_path: str) -> None:
    fig, ax = _new_figure()

    NW, NH = 3.6, 0.85
    DW, DH = 3.6, 1.2

    xc = 5.5
    xY = 2.0
    xN = 9.0

    y_start = 6.0
    y_login = 4.95
    y_list = 3.9
    y_detail = 2.85
    y_diamond = 1.5
    y_b1 = 0.0
    y_b2 = -1.3
    y_b3 = -2.6   # N 分支多一步
    y_end = -4.0

    draw_rounded_rect(ax, xc, y_start, NW, NH, "开始")
    draw_rect(ax, xc, y_login, NW, NH, "管理员登录系统")
    draw_rect(ax, xc, y_list, NW, NH, "查看待审核房源列表")
    draw_rect(ax, xc, y_detail, NW, NH, "选择房源查看详情")
    draw_diamond(ax, xc, y_diamond, DW, DH, "是否通过审核")

    # Y 分支（左）
    draw_rect(ax, xY, y_b1, NW, NH, "房源状态设为“已上架”")
    draw_rect(ax, xY, y_b2, NW, NH + 0.3, "发送审核通过消息\n给房东")

    # N 分支（右）
    draw_rect(ax, xN, y_b1, NW, NH, "输入驳回原因")
    draw_rect(ax, xN, y_b2, NW, NH, "房源状态设为“已下架”")
    draw_rect(ax, xN, y_b3, NW, NH + 0.3, "发送审核未通过消息\n给房东")

    draw_rounded_rect(ax, xc, y_end, NW, NH, "结束")

    # 主线
    draw_arrow(ax, bottom(xc, y_start, NH), top(xc, y_login, NH))
    draw_arrow(ax, bottom(xc, y_login, NH), top(xc, y_list, NH))
    draw_arrow(ax, bottom(xc, y_list, NH), top(xc, y_detail, NH))
    draw_arrow(ax, bottom(xc, y_detail, NH), (xc, y_diamond + DH / 2))

    # Y 分支连线
    draw_polyline_arrow(
        ax,
        [
            (xc - DW / 2, y_diamond),
            (xY, y_diamond),
            top(xY, y_b1, NH),
        ],
    )
    draw_label(ax, xc - DW / 2 - 0.35, y_diamond + 0.22, "Y")
    draw_arrow(ax, bottom(xY, y_b1, NH), top(xY, y_b2, NH + 0.3))

    # N 分支连线
    draw_polyline_arrow(
        ax,
        [
            (xc + DW / 2, y_diamond),
            (xN, y_diamond),
            top(xN, y_b1, NH),
        ],
    )
    draw_label(ax, xc + DW / 2 + 0.35, y_diamond + 0.22, "N")
    draw_arrow(ax, bottom(xN, y_b1, NH), top(xN, y_b2, NH))
    draw_arrow(ax, bottom(xN, y_b2, NH), top(xN, y_b3, NH + 0.3))

    # 两分支汇合到 结束
    draw_polyline_arrow(
        ax,
        [
            bottom(xY, y_b2, NH + 0.3),
            (xY, y_end),
            left(xc, y_end, NW),
        ],
    )
    draw_polyline_arrow(
        ax,
        [
            bottom(xN, y_b3, NH + 0.3),
            (xN, y_end),
            right(xc, y_end, NW),
        ],
    )

    _finalize(fig, ax, (-0.2, 11.2), (-4.9, 7.0), "图 5-3 房源审核流程图", out_path)


# --------------------------------------------------------------------------- #
# 图 5-4 房源预约流程图
# --------------------------------------------------------------------------- #
def build_appointment(out_path: str) -> None:
    fig, ax = _new_figure()

    NW, NH = 4.0, 0.85
    DW, DH = 4.0, 1.15

    xc = 6.4
    xY_repeat = 11.4  # 右侧"已有预约记录"提示
    xL_accept = 2.2   # 左侧 Y 分支（接受）
    xR_reject = 10.6  # 右侧 N 分支（拒绝）

    y = {
        "start": 9.4,
        "login": 8.35,
        "browse": 7.30,
        "select": 6.25,
        "d_dup": 5.0,
        "create": 3.7,
        "notify_ll": 2.65,
        "d_accept": 1.4,
        "b_y1": -0.1,
        "b_y2": -1.55,
        "end": -2.9,
    }

    draw_rounded_rect(ax, xc, y["start"], NW, NH, "开始")
    draw_rect(ax, xc, y["login"], NW, NH, "用户登录系统")
    draw_rect(ax, xc, y["browse"], NW, NH, "浏览房源列表")
    draw_rect(ax, xc, y["select"], NW, NH + 0.3, "选择房源，\n输入预约时间")
    draw_diamond(ax, xc, y["d_dup"], DW, DH, "是否存在重复预约")
    draw_rect(ax, xc, y["create"], NW, NH, "创建预约记录")
    draw_rect(ax, xc, y["notify_ll"], NW, NH + 0.3, "发送预约消息\n通知房东")
    draw_diamond(ax, xc, y["d_accept"], DW, DH, "房东是否接受")

    draw_rect(ax, xY_repeat, y["d_dup"], NW, NH, "提示：已有预约记录")

    # 接受（左分支）
    draw_rect(
        ax,
        xL_accept,
        y["b_y1"],
        NW,
        NH + 0.35,
        "预约状态设为“已接受”\n房源加入用户收藏",
    )
    draw_rect(ax, xL_accept, y["b_y2"], NW, NH, "通知用户")

    # 拒绝（右分支）
    draw_rect(ax, xR_reject, y["b_y1"], NW, NH, "预约状态设为“已拒绝”")
    draw_rect(ax, xR_reject, y["b_y2"], NW, NH, "通知用户")

    draw_rounded_rect(ax, xc, y["end"], NW, NH, "结束")

    # 主线箭头（顶部）
    draw_arrow(ax, bottom(xc, y["start"], NH), top(xc, y["login"], NH))
    draw_arrow(ax, bottom(xc, y["login"], NH), top(xc, y["browse"], NH))
    draw_arrow(ax, bottom(xc, y["browse"], NH), top(xc, y["select"], NH + 0.3))

    draw_arrow(ax, bottom(xc, y["select"], NH + 0.3), (xc, y["d_dup"] + DH / 2))
    # 重复预约 N -> 创建预约
    draw_arrow(ax, (xc, y["d_dup"] - DH / 2), top(xc, y["create"], NH))
    draw_label(ax, xc + 0.22, (y["d_dup"] - DH / 2 + y["create"] + NH / 2) / 2, "N")
    draw_arrow(ax, bottom(xc, y["create"], NH), top(xc, y["notify_ll"], NH + 0.3))
    draw_arrow(ax, bottom(xc, y["notify_ll"], NH + 0.3), (xc, y["d_accept"] + DH / 2))

    # 重复预约 Y -> 提示 -> 结束
    draw_polyline_arrow(
        ax,
        [
            (xc + DW / 2, y["d_dup"]),
            left(xY_repeat, y["d_dup"], NW),
        ],
    )
    draw_label(
        ax,
        (xc + DW / 2 + xY_repeat - NW / 2) / 2,
        y["d_dup"] + 0.22,
        "Y",
    )
    draw_polyline_arrow(
        ax,
        [
            (xY_repeat, y["d_dup"] - NH / 2),
            (xY_repeat, y["end"]),
            right(xc, y["end"], NW),
        ],
    )

    # 接受 Y 分支（左）
    draw_polyline_arrow(
        ax,
        [
            (xc - DW / 2, y["d_accept"]),
            (xL_accept, y["d_accept"]),
            top(xL_accept, y["b_y1"], NH + 0.35),
        ],
    )
    draw_label(ax, xc - DW / 2 - 0.35, y["d_accept"] + 0.22, "Y")
    draw_arrow(
        ax,
        bottom(xL_accept, y["b_y1"], NH + 0.35),
        top(xL_accept, y["b_y2"], NH),
    )

    # 拒绝 N 分支（右）
    draw_polyline_arrow(
        ax,
        [
            (xc + DW / 2, y["d_accept"]),
            (xR_reject, y["d_accept"]),
            top(xR_reject, y["b_y1"], NH),
        ],
    )
    draw_label(ax, xc + DW / 2 + 0.35, y["d_accept"] + 0.22, "N")
    draw_arrow(
        ax,
        bottom(xR_reject, y["b_y1"], NH),
        top(xR_reject, y["b_y2"], NH),
    )

    # 两个分支终点汇合到 结束
    draw_polyline_arrow(
        ax,
        [
            bottom(xL_accept, y["b_y2"], NH),
            (xL_accept, y["end"]),
            left(xc, y["end"], NW),
        ],
    )
    draw_polyline_arrow(
        ax,
        [
            bottom(xR_reject, y["b_y2"], NH),
            (xR_reject, y["end"]),
            right(xc, y["end"], NW),
        ],
    )

    _finalize(fig, ax, (-0.2, 13.6), (-3.8, 10.4), "图 5-4 房源预约流程图", out_path)


# --------------------------------------------------------------------------- #
# 图 5-5 房源收藏流程图
# --------------------------------------------------------------------------- #
def build_favorite(out_path: str) -> None:
    fig, ax = _new_figure()

    NW, NH = 3.2, 0.8
    DW, DH = 3.4, 1.15

    xc = 4.6
    xR = 9.2
    y = [6.4, 5.4, 4.3, 3.2, 1.8, 0.5, -0.55, -1.55]
    labels = [
        ("rrect", "开始"),
        ("rect", "用户登录系统"),
        ("rect", "浏览房源"),
        ("rect", "点击收藏按钮"),
        ("diamond", "是否已收藏该房源"),
        ("rect", "添加收藏记录"),
        ("rect", "收藏成功"),
        ("rrect", "结束"),
    ]

    for cy, (kind, text) in zip(y, labels):
        if kind == "rrect":
            draw_rounded_rect(ax, xc, cy, NW, NH, text)
        elif kind == "rect":
            draw_rect(ax, xc, cy, NW, NH, text)
        else:
            draw_diamond(ax, xc, cy, DW, DH, text)

    draw_rect(ax, xR, y[4], NW, NH, "提示：已在收藏中")

    def _h(kind: str) -> float:
        return DH if kind == "diamond" else NH

    # 顺序箭头
    for i in range(len(y) - 1):
        k1, _ = labels[i]
        k2, _ = labels[i + 1]
        s = (xc, y[i] - _h(k1) / 2)
        e = (xc, y[i + 1] + _h(k2) / 2)
        draw_arrow(ax, s, e)
        if i == 4:  # 菱形 N -> 添加收藏记录
            draw_label(ax, xc + 0.22, (y[i] - _h(k1) / 2 + y[i + 1] + _h(k2) / 2) / 2, "N")

    # Y 分支 -> 提示 -> 结束
    draw_polyline_arrow(
        ax,
        [
            (xc + DW / 2, y[4]),
            left(xR, y[4], NW),
        ],
    )
    draw_label(ax, (xc + DW / 2 + xR - NW / 2) / 2, y[4] + 0.22, "Y")
    draw_polyline_arrow(
        ax,
        [
            (xR, y[4] - NH / 2),
            (xR, y[-1]),
            right(xc, y[-1], NW),
        ],
    )

    _finalize(fig, ax, (0.6, 11.4), (-2.4, 7.2), "图 5-5 房源收藏流程图", out_path)


# --------------------------------------------------------------------------- #
# 图 5-6 房源租赁或购买流程图（三列蛇形布局）
# --------------------------------------------------------------------------- #
def build_order(out_path: str) -> None:
    fig, ax = _new_figure()

    NW, NH = 2.8, 0.7
    NW2 = 3.0
    DW, DH = 3.0, 1.0
    H2 = NH + 0.3    # 两行文本节点高度

    xA, xB, xC = 2.0, 6.2, 10.4

    # A 列自上而下：开始、登录、浏览选择、◇自有、提示（Y 分支）
    yA = [5.80, 4.80, 3.65, 2.35, 1.05]
    draw_rounded_rect(ax, xA, yA[0], NW, NH, "开始")
    draw_rect(ax, xA, yA[1], NW, NH, "用户登录系统")
    draw_rect(ax, xA, yA[2], NW, H2, "浏览房源，选择\n租赁或购买")
    draw_diamond(ax, xA, yA[3], DW, DH, "是否为自己的房源")
    draw_rect(ax, xA, yA[4], NW, H2, "提示：不能操作\n自己的房源")

    # B 列自下而上：创建订单、合同草稿、通知双方、编辑合同、◇都完成
    yB = [1.05, 2.05, 3.20, 4.35, 5.50]
    draw_rect(ax, xB, yB[0], NW, NH, "创建订单")
    draw_rect(ax, xB, yB[1], NW, NH, "系统生成合同草稿")
    draw_rect(ax, xB, yB[2], NW, H2, "通知双方\n（房东和用户）")
    draw_rect(ax, xB, yB[3], NW, NH, "双方编辑合同信息")
    draw_diamond(ax, xB, yB[4], DW, DH, "双方是否都已编辑完成")

    # C 列自上而下：签署、更新金额、更新状态、生成合同、通知交易完成
    yC = [5.50, 4.30, 3.20, 2.05, 0.90]
    draw_rect(ax, xC, yC[0], NW, NH, "确认合同签署")
    draw_rect(ax, xC, yC[1], NW, H2, "更新订单金额和\n支付状态")
    draw_rect(ax, xC, yC[2], NW, H2, "更新房源状态为\n“已租 / 已售”")
    draw_rect(ax, xC, yC[3], NW, NH, "生成合同")
    draw_rect(ax, xC, yC[4], NW, H2, "通知双方\n交易完成")

    # 结束：放在底部中央
    x_end = (xA + xC) / 2
    y_end = -0.4
    draw_rounded_rect(ax, x_end, y_end, NW, NH, "结束")

    # ---- A 列连线 ----
    draw_arrow(ax, bottom(xA, yA[0], NH), top(xA, yA[1], NH))
    draw_arrow(ax, bottom(xA, yA[1], NH), top(xA, yA[2], H2))
    draw_arrow(ax, bottom(xA, yA[2], H2), (xA, yA[3] + DH / 2))
    # ◇自有 Y 分支 -> 提示
    draw_arrow(ax, (xA, yA[3] - DH / 2), top(xA, yA[4], H2))
    draw_label(ax, xA + 0.22, (yA[3] - DH / 2 + yA[4] + H2 / 2) / 2, "Y")
    # 提示 -> 结束
    draw_polyline_arrow(
        ax,
        [
            bottom(xA, yA[4], H2),
            (xA, y_end),
            left(x_end, y_end, NW),
        ],
    )

    # ◇自有 N 分支 -> 跨到 B 列 创建订单
    draw_polyline_arrow(
        ax,
        [
            right(xA, yA[3], DW),
            ((xA + xB) / 2, yA[3]),
            ((xA + xB) / 2, yB[0]),
            left(xB, yB[0], NW),
        ],
    )
    draw_label(ax, (xA + DW / 2 + (xA + xB) / 2) / 2, yA[3] + 0.22, "N")

    # ---- B 列连线（自下而上） ----
    draw_arrow(ax, top(xB, yB[0], NH), bottom(xB, yB[1], NH))
    draw_arrow(ax, top(xB, yB[1], NH), bottom(xB, yB[2], H2))
    draw_arrow(ax, top(xB, yB[2], H2), bottom(xB, yB[3], NH))
    draw_arrow(ax, top(xB, yB[3], NH), (xB, yB[4] - DH / 2))

    # ◇都完成 N -> 回到 "双方编辑合同信息"（B 列左走道）
    lane_x = xB - DW / 2 - 0.7
    draw_polyline_arrow(
        ax,
        [
            (xB - DW / 2, yB[4]),
            (lane_x, yB[4]),
            (lane_x, yB[3]),
            left(xB, yB[3], NW),
        ],
    )
    draw_label(ax, xB - DW / 2 - 0.35, yB[4] + 0.22, "N")

    # ◇都完成 Y -> 跨到 C 列 "确认合同签署"（等高水平箭头）
    draw_arrow(ax, right(xB, yB[4], DW), left(xC, yC[0], NW))
    draw_label(ax, (xB + DW / 2 + xC - NW / 2) / 2, yC[0] + 0.22, "Y")

    # ---- C 列连线（自上而下） ----
    draw_arrow(ax, bottom(xC, yC[0], NH), top(xC, yC[1], H2))
    draw_arrow(ax, bottom(xC, yC[1], H2), top(xC, yC[2], H2))
    draw_arrow(ax, bottom(xC, yC[2], H2), top(xC, yC[3], NH))
    draw_arrow(ax, bottom(xC, yC[3], NH), top(xC, yC[4], H2))
    # 通知交易完成 -> 结束
    draw_polyline_arrow(
        ax,
        [
            bottom(xC, yC[4], H2),
            (xC, y_end),
            right(x_end, y_end, NW),
        ],
    )

    _finalize(fig, ax, (0.3, 12.1), (-1.1, 6.4), "图 5-6 房源租赁或购买流程图", out_path)


# --------------------------------------------------------------------------- #
# 入口
# --------------------------------------------------------------------------- #
def main() -> None:
    out_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "diagrams")
    os.makedirs(out_dir, exist_ok=True)

    print(f"[font] 使用字体: {FONT_NAME}")

    tasks = [
        ("flow_login.png", build_login),
        ("flow_publish.png", build_publish),
        ("flow_audit.png", build_audit),
        ("flow_appointment.png", build_appointment),
        ("flow_favorite.png", build_favorite),
        ("flow_order.png", build_order),
    ]
    for name, fn in tasks:
        path = os.path.join(out_dir, name)
        fn(path)
        print(f"[ok]  生成 {path}")


if __name__ == "__main__":
    main()
