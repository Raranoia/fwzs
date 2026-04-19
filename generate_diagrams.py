"""Generate architecture / UML-style diagrams for the fwzs project.

Outputs PNG files under ``diagrams/``. Uses matplotlib only.

Run:
    python3 generate_diagrams.py
"""

from __future__ import annotations

import os
from typing import Iterable, List, Sequence, Tuple

import matplotlib
matplotlib.use("Agg")

import matplotlib.pyplot as plt
from matplotlib import font_manager
from matplotlib.patches import Circle, Ellipse, FancyBboxPatch, Polygon, Rectangle
from matplotlib.lines import Line2D


# ---------------------------------------------------------------------------
# Font setup
# ---------------------------------------------------------------------------
def _resolve_chinese_font() -> str:
    """Return a font family name that can render Chinese glyphs."""
    preferred = [
        "SimHei",
        "Noto Sans CJK SC",
        "Source Han Sans SC",
        "WenQuanYi Zen Hei",
        "WenQuanYi Micro Hei",
        "Microsoft YaHei",
        "PingFang SC",
        "Heiti SC",
    ]
    available = {f.name for f in font_manager.fontManager.ttflist}
    for name in preferred:
        if name in available:
            return name
    # Fall back: scan ttc/otc files for any CJK-capable font.
    for font in font_manager.fontManager.ttflist:
        if any(token in font.name.lower() for token in ("cjk", "hei", "song", "ming", "kai")):
            return font.name
    return "DejaVu Sans"


CN_FONT = _resolve_chinese_font()

plt.rcParams["font.family"] = [CN_FONT]
plt.rcParams["font.size"] = 10.5  # Word "5号" ≈ 10.5pt
plt.rcParams["axes.unicode_minus"] = False


# Global constants -----------------------------------------------------------
FIG_W = 8.27  # inches (A4 width)
FIG_H = 5.83  # inches (A4 half-height)
DPI = 150

OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "diagrams")
os.makedirs(OUT_DIR, exist_ok=True)


# ---------------------------------------------------------------------------
# Low-level drawing helpers
# ---------------------------------------------------------------------------
def _new_axes(figsize: Tuple[float, float] = (FIG_W, FIG_H)):
    fig, ax = plt.subplots(figsize=figsize, dpi=DPI)
    ax.set_aspect("equal")
    ax.axis("off")
    return fig, ax


def _save(fig, path: str) -> None:
    fig.savefig(path, dpi=DPI, bbox_inches="tight", facecolor="white")
    plt.close(fig)


def _stick_figure(ax, cx: float, cy: float, scale: float = 1.0, label: str | None = None) -> None:
    """Draw a simple stick figure centered at (cx, cy)."""
    head_r = 0.25 * scale
    head_cy = cy + 1.6 * scale
    ax.add_patch(Circle((cx, head_cy), head_r, fill=False, linewidth=1.6))
    # body
    body_top = head_cy - head_r
    body_bottom = cy + 0.2 * scale
    ax.add_line(Line2D([cx, cx], [body_top, body_bottom], linewidth=1.6, color="black"))
    # arms
    ax.add_line(Line2D(
        [cx - 0.6 * scale, cx + 0.6 * scale],
        [cy + 1.0 * scale, cy + 1.0 * scale],
        linewidth=1.6, color="black",
    ))
    # legs
    ax.add_line(Line2D([cx, cx - 0.5 * scale], [body_bottom, cy - 0.9 * scale],
                       linewidth=1.6, color="black"))
    ax.add_line(Line2D([cx, cx + 0.5 * scale], [body_bottom, cy - 0.9 * scale],
                       linewidth=1.6, color="black"))
    if label is not None:
        ax.text(cx, cy - 1.2 * scale, label, ha="center", va="top", fontsize=10.5)


def _ellipse(ax, cx: float, cy: float, w: float, h: float, text: str) -> None:
    ax.add_patch(Ellipse((cx, cy), w, h, fill=False, linewidth=1.3))
    ax.text(cx, cy, text, ha="center", va="center", fontsize=10.5)


def _rect(ax, cx: float, cy: float, w: float, h: float, text: str,
          fontsize: float = 10.5) -> None:
    ax.add_patch(Rectangle((cx - w / 2, cy - h / 2), w, h, fill=False, linewidth=1.3))
    ax.text(cx, cy, text, ha="center", va="center", fontsize=fontsize)


def _diamond(ax, cx: float, cy: float, w: float, h: float, text: str) -> None:
    pts = [(cx, cy + h / 2), (cx + w / 2, cy), (cx, cy - h / 2), (cx - w / 2, cy)]
    ax.add_patch(Polygon(pts, closed=True, fill=False, linewidth=1.3))
    ax.text(cx, cy, text, ha="center", va="center", fontsize=10.5)


def _line(ax, p1: Tuple[float, float], p2: Tuple[float, float]) -> None:
    ax.add_line(Line2D([p1[0], p2[0]], [p1[1], p2[1]], linewidth=1.1, color="black"))


def _arrow(ax, p1: Tuple[float, float], p2: Tuple[float, float]) -> None:
    ax.annotate(
        "", xy=p2, xytext=p1,
        arrowprops=dict(arrowstyle="->", color="black", lw=1.1,
                        shrinkA=0, shrinkB=0),
    )


def _edge_point_ellipse(cx: float, cy: float, w: float, h: float,
                        tx: float, ty: float) -> Tuple[float, float]:
    """Return the intersection of the ray from (cx, cy) to (tx, ty) with the ellipse boundary."""
    dx = tx - cx
    dy = ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    a = w / 2.0
    b = h / 2.0
    # Solve (dx*t/a)^2 + (dy*t/b)^2 = 1  ->  t = 1 / sqrt((dx/a)^2 + (dy/b)^2)
    t = 1.0 / ((dx / a) ** 2 + (dy / b) ** 2) ** 0.5
    return cx + dx * t, cy + dy * t


def _edge_point_rect(cx: float, cy: float, w: float, h: float,
                     tx: float, ty: float) -> Tuple[float, float]:
    dx = tx - cx
    dy = ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    hx = w / 2.0
    hy = h / 2.0
    scale_x = hx / abs(dx) if dx != 0 else float("inf")
    scale_y = hy / abs(dy) if dy != 0 else float("inf")
    s = min(scale_x, scale_y)
    return cx + dx * s, cy + dy * s


def _edge_point_diamond(cx: float, cy: float, w: float, h: float,
                        tx: float, ty: float) -> Tuple[float, float]:
    dx = tx - cx
    dy = ty - cy
    if dx == 0 and dy == 0:
        return cx, cy
    # Diamond: |x|/a + |y|/b = 1
    a = w / 2.0
    b = h / 2.0
    t = 1.0 / (abs(dx) / a + abs(dy) / b)
    return cx + dx * t, cy + dy * t


# ---------------------------------------------------------------------------
# 1. Use case diagrams
# ---------------------------------------------------------------------------
def draw_usecase(filename: str, actor_label: str, usecases: Sequence[str],
                 title: str) -> None:
    fig, ax = _new_axes((FIG_W, FIG_H))

    # Actor on the left
    actor_x = 1.2
    actor_y = 5.0
    _stick_figure(ax, actor_x, actor_y, scale=0.8, label=actor_label)

    # Use-case ellipses stacked vertically on the right
    n = len(usecases)
    ell_w, ell_h = 3.4, 0.95
    x_right = 7.3
    top = 9.2
    bottom = 0.8
    if n == 1:
        ys = [(top + bottom) / 2]
    else:
        step = (top - bottom) / (n - 1)
        ys = [top - i * step for i in range(n)]

    # Source point on actor's body (right hand side)
    src = (actor_x + 0.6, actor_y + 1.0)

    for uc, y in zip(usecases, ys):
        _ellipse(ax, x_right, y, ell_w, ell_h, uc)
        edge = _edge_point_ellipse(x_right, y, ell_w, ell_h, src[0], src[1])
        _arrow(ax, src, edge)

    # Title centered at bottom
    ax.text((actor_x + x_right) / 2, -0.6, title, ha="center", va="top",
            fontsize=10.5)

    ax.set_xlim(0, 10)
    ax.set_ylim(-1.5, 10)
    _save(fig, os.path.join(OUT_DIR, filename))


# ---------------------------------------------------------------------------
# 2. Entity diagrams
# ---------------------------------------------------------------------------
def draw_entity(filename: str, entity_name: str, attributes: Sequence[str],
                title: str) -> None:
    fig, ax = _new_axes((FIG_W, FIG_H))

    cx, cy = 5.0, 3.0
    rect_w, rect_h = 2.6, 1.2
    _rect(ax, cx, cy, rect_w, rect_h, entity_name)

    import math
    n = len(attributes)
    radius_x = 3.6
    radius_y = 2.2
    ell_w, ell_h = 1.9, 0.75

    # Start at top, go clockwise
    for i, attr in enumerate(attributes):
        angle = math.pi / 2 - 2 * math.pi * i / n
        ax_x = cx + radius_x * math.cos(angle)
        ax_y = cy + radius_y * math.sin(angle)
        _ellipse(ax, ax_x, ax_y, ell_w, ell_h, attr)

        # Connect: from rectangle edge to ellipse edge
        r1 = _edge_point_rect(cx, cy, rect_w, rect_h, ax_x, ax_y)
        r2 = _edge_point_ellipse(ax_x, ax_y, ell_w, ell_h, cx, cy)
        _line(ax, r1, r2)

    ax.text(cx, -0.3, title, ha="center", va="top", fontsize=10.5)

    ax.set_xlim(0, 10)
    ax.set_ylim(-1.0, 6.5)
    _save(fig, os.path.join(OUT_DIR, filename))


# ---------------------------------------------------------------------------
# 3. E-R diagram
# ---------------------------------------------------------------------------
def draw_er_diagram(filename: str, title: str) -> None:
    # Wider canvas so entities, diamonds and lines don't collide.
    fig, ax = _new_axes((15.0, 9.5))

    ent_w, ent_h = 1.9, 0.9
    rel_w, rel_h = 1.6, 0.8

    entities = {
        "用户地址": (1.5, 7.8),
        "用户":     (7.0, 7.8),
        "消息":     (12.5, 7.8),
        "房源图片": (1.5, 1.2),
        "房源":     (7.0, 1.2),
        "房源审核": (12.5, 1.2),
        # 订单 / 合同 placed as a stand-alone vertical cluster on the right.
        "订单":     (15.0, 5.8),
        "合同":     (15.0, 3.2),
    }

    for name, (x, y) in entities.items():
        _rect(ax, x, y, ent_w, ent_h, name)

    # --- Relationships ----------------------------------------------------
    # Four user<->house relationships spread across the middle row.
    user_house_diamonds = [
        (2.5, 4.5,  "发布"),
        (5.0, 4.5,  "预约"),
        (8.0, 4.5,  "收藏"),
        (10.5, 4.5, "下单"),
    ]

    relationships = [
        # (x, y, name, (entity, entity_card, rel_side_card), ...)
        (4.2, 7.8,  "拥有", ("用户地址", "N", "1"),  ("用户",    "1", "N")),
        (9.7, 7.8,  "接收", ("用户",     "1", "N"),  ("消息",    "N", "1")),
        (4.2, 1.2,  "包含", ("房源图片", "N", "1"),  ("房源",    "1", "N")),
        (9.7, 1.2,  "审核", ("房源",     "1", "N"),  ("房源审核","N", "1")),
        (15.0, 4.5, "生成", ("订单",     "1", "1"),  ("合同",    "1", "1")),
    ]
    for dx, dy, name in user_house_diamonds:
        relationships.append(
            (dx, dy, name,
             ("用户", "1", "N"),
             ("房源", "N", "1"))
        )

    for rx, ry, rname, (a, a_card_ent, a_card_rel), (b, b_card_ent, b_card_rel) in relationships:
        _diamond(ax, rx, ry, rel_w, rel_h, rname)
        for ent_name, card_ent, card_rel in (
            (a, a_card_ent, a_card_rel),
            (b, b_card_ent, b_card_rel),
        ):
            ex, ey = entities[ent_name]
            p1 = _edge_point_diamond(rx, ry, rel_w, rel_h, ex, ey)
            p2 = _edge_point_rect(ex, ey, ent_w, ent_h, rx, ry)
            _line(ax, p1, p2)

            # Offset label perpendicular to the line for readability.
            import math as _math
            dx, dy = p2[0] - p1[0], p2[1] - p1[1]
            length = _math.hypot(dx, dy) or 1.0
            nx, ny = -dy / length, dx / length  # unit normal

            # Label near the diamond side (rel cardinality).
            rel_lx = p1[0] + 0.22 * dx + 0.22 * nx
            rel_ly = p1[1] + 0.22 * dy + 0.22 * ny
            # Label near the entity side (entity cardinality).
            ent_lx = p2[0] - 0.22 * dx + 0.22 * nx
            ent_ly = p2[1] - 0.22 * dy + 0.22 * ny

            ax.text(rel_lx, rel_ly, card_rel,
                    ha="center", va="center", fontsize=10.5)
            ax.text(ent_lx, ent_ly, card_ent,
                    ha="center", va="center", fontsize=10.5)

    ax.text(7.5, -0.6, title, ha="center", va="top", fontsize=10.5)

    ax.set_xlim(-0.5, 17.0)
    ax.set_ylim(-1.2, 9.5)
    _save(fig, os.path.join(OUT_DIR, filename))


# ---------------------------------------------------------------------------
# 4. System structure diagram (tree)
# ---------------------------------------------------------------------------
def _vertical_text(s: str) -> str:
    """Return a string where each character is on its own line (for narrow boxes)."""
    return "\n".join(list(s))


def draw_system_structure(filename: str, title: str) -> None:
    fig, ax = _new_axes((14.0, 9.0))

    # Root
    root_text = "房屋租售平台系统"
    root_xy = (12.0, 11.2)
    root_w, root_h = 3.6, 1.0
    _rect(ax, *root_xy, root_w, root_h, root_text)

    # Second layer
    level2 = [
        ("用户功能", 3.5),
        ("房东功能", 12.0),
        ("管理员功能", 20.5),
    ]
    l2_y = 8.8
    l2_w, l2_h = 2.6, 0.95

    l2_centers = {}
    for name, x in level2:
        _rect(ax, x, l2_y, l2_w, l2_h, name)
        l2_centers[name] = (x, l2_y)
        p1 = _edge_point_rect(root_xy[0], root_xy[1], root_w, root_h, x, l2_y)
        p2 = _edge_point_rect(x, l2_y, l2_w, l2_h, root_xy[0], root_xy[1])
        _line(ax, p1, p2)

    # Third layer: narrow boxes with vertically-stacked characters.
    user_funcs = [
        "注册和登录", "个人信息管理", "房源列表与搜索", "看房预约",
        "房源收藏", "房源租赁与购买", "消息管理",
    ]
    landlord_funcs = [
        "注册和登录", "个人信息管理", "房源发布", "房源管理",
        "预约管理", "房源业务管理", "消息管理",
    ]
    admin_funcs = [
        "登录", "个人信息管理", "房源审核", "用户管理",
        "数据分析", "消息管理",
    ]

    def draw_children(parent_name: str, children: Sequence[str],
                      child_spacing: float, child_w: float = 0.7) -> None:
        px, py = l2_centers[parent_name]
        n = len(children)
        max_chars = max(len(c) for c in children)
        child_h = 0.48 * max_chars + 0.3
        top_y = py - l2_h / 2 - 0.7
        bottom_y = top_y - child_h

        total_span = (n - 1) * child_spacing
        left = px - total_span / 2
        xs = [left + i * child_spacing for i in range(n)]

        bus_y = top_y + 0.3
        ax.add_line(Line2D([px, px], [py - l2_h / 2, bus_y], linewidth=1.1, color="black"))
        ax.add_line(Line2D([xs[0], xs[-1]], [bus_y, bus_y], linewidth=1.1, color="black"))

        for cx, label in zip(xs, children):
            ax.add_line(Line2D([cx, cx], [bus_y, top_y], linewidth=1.1, color="black"))
            cy = (top_y + bottom_y) / 2
            _rect(ax, cx, cy, child_w, child_h, _vertical_text(label), fontsize=9.0)

    draw_children("用户功能",   user_funcs,     child_spacing=1.1)
    draw_children("房东功能",   landlord_funcs, child_spacing=1.1)
    draw_children("管理员功能", admin_funcs,    child_spacing=1.1)

    ax.text(root_xy[0], -0.4, title, ha="center", va="top", fontsize=10.5)

    ax.set_xlim(-0.5, 25.0)
    ax.set_ylim(-1.0, 12.5)
    _save(fig, os.path.join(OUT_DIR, filename))


# ---------------------------------------------------------------------------
# Data definitions
# ---------------------------------------------------------------------------
USECASE_DEFS = [
    ("usecase_user.png", "用户", [
        "注册和登录", "个人信息管理", "房源列表与搜索", "看房预约",
        "房源收藏", "房源租赁与购买", "消息管理",
    ], "图 3-1 用户用例图"),
    ("usecase_landlord.png", "房东", [
        "注册和登录", "个人信息管理", "房源发布", "房源管理",
        "预约管理", "房源业务管理", "消息管理",
    ], "图 3-2 房东用例图"),
    ("usecase_admin.png", "管理员", [
        "登录", "个人信息管理", "房源审核", "用户管理",
        "数据分析", "消息管理",
    ], "图 3-3 管理员用例图"),
]

ENTITY_DEFS = [
    ("entity_user.png", "用户", [
        "用户名", "密码", "手机号", "邮箱", "昵称", "真实姓名", "角色", "状态",
    ], "图 4-1 用户实体图"),
    ("entity_user_address.png", "用户地址", [
        "联系人", "联系电话", "省份", "城市", "区县", "详细地址", "是否默认",
    ], "图 4-2 用户地址实体图"),
    ("entity_house.png", "房源", [
        "标题", "类型", "户型", "面积", "价格", "地址", "状态", "房东ID",
    ], "图 4-3 房源实体图"),
    ("entity_house_image.png", "房源图片", [
        "房源ID", "图片地址", "是否主图", "排序",
    ], "图 4-4 房源图片实体图"),
    ("entity_house_audit.png", "房源审核", [
        "房源ID", "审核人ID", "审核状态", "审核意见", "审核时间",
    ], "图 4-5 房源审核实体图"),
    ("entity_appointment.png", "预约", [
        "用户ID", "房源ID", "预约时间", "用户电话", "房东电话", "状态",
    ], "图 4-6 预约实体图"),
    ("entity_favorite.png", "收藏", [
        "用户ID", "房源ID", "创建时间",
    ], "图 4-7 收藏实体图"),
    ("entity_order.png", "订单", [
        "订单编号", "用户ID", "房源ID", "订单类型", "总金额", "支付状态",
    ], "图 4-8 订单实体图"),
    ("entity_message.png", "消息", [
        "发送者ID", "接收者ID", "消息类型", "标题", "内容", "是否已读",
    ], "图 4-9 消息实体图"),
    ("entity_contract.png", "合同", [
        "合同编号", "订单ID", "合同类型", "合同状态", "租金总额", "成交价", "交易日期",
    ], "图 4-10 合同实体图"),
]


def main() -> None:
    for fname, actor, ucs, title in USECASE_DEFS:
        draw_usecase(fname, actor, ucs, title)
        print(f"  wrote {fname}")

    for fname, entity, attrs, title in ENTITY_DEFS:
        draw_entity(fname, entity, attrs, title)
        print(f"  wrote {fname}")

    draw_er_diagram("er_diagram.png", "图 4-11 系统E-R图")
    print("  wrote er_diagram.png")

    draw_system_structure("system_structure.png", "图 4-12 系统功能结构图")
    print("  wrote system_structure.png")

    print(f"\nAll diagrams written to: {OUT_DIR}")
    print(f"Font used: {CN_FONT}")


if __name__ == "__main__":
    main()
