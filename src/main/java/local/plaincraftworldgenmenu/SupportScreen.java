package local.plaincraftworldgenmenu;

import java.net.URI;
import java.util.List;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5489;
import net.minecraft.class_7919;
import org.lwjgl.glfw.GLFW;

/** Local artwork. External links use Minecraft's desktop browser launcher. */
final class SupportScreen extends class_437 {
    static final String TITLE = "请作者喝杯奶茶";
    private static final String GROUP = "860236044";
    private static final URI JOIN = URI.create("https://qm.qq.com/q/lAiYS9HTPi");
    private static final URI AFDIAN = URI.create("https://afdian.com/a/yunyousihai");
    private static final URI GITHUB = URI.create("https://github.com/My-World-Traveling-the-World");
    private static final String INVITE = "不管你是从哪个渠道下载的《云游四海》，都欢迎进群坐坐。遇到 Bug 反馈、发报错日志，或者平时进来聊聊天、晒晒旅途截图、潜水看更新动态都很欢迎。\n"
            + "加群验证填任意一位共创者的名字就能过：CAIMEO、AC6、烧烧狐狸、白、水墨春雨天。";
    private static final int JADE = 0xff9bdfd3;
    private static final int LINE = 11;
    private static final int INVITE_LINE = 10;

    // Sample each QR from its own poster, including a white quiet zone.
    private record Picture(String name, class_2960 texture, int width, int height, int u, int v, int size) {
        Picture(String name, String file, int width, int height, int u, int v, int size) {
            this(name, class_2960.method_60655("wayfaring_menu", "textures/gui/support/" + file + ".png"),
                    width, height, u, v, size);
        }

        void code(class_332 g, int x, int y, int side) {
            int pad = Math.max(2, side / 32);
            g.method_25294(x, y, x + side, y + side, 0xffffffff);
            g.method_25293(texture, x + pad, y + pad, side - pad * 2, side - pad * 2, u, v, size, size, width, height);
        }
    }

    private static final List<Picture> METHODS = List.of(
            new Picture("微信", "wechat", 1300, 1769, 313, 398, 673),
            new Picture("支付宝", "alipay", 1260, 1890, 207, 669, 845),
            new Picture("爱发电", "afdian", 720, 1014, 235, 507, 246));
    private static final Picture GROUP_CODE = new Picture("云游四海交流群", "group", 1040, 1040, 0, 0, 1040);
    private record Paragraph(class_5489 text, int color) {}

    private final class_437 parent;
    private final int scene;
    private final class_4185[] tabs = new class_4185[METHODS.size()];
    private Picture selected = METHODS.getFirst();
    private Picture enlarged;
    private boolean poster;
    private int left, top, width, height, columnX, columnWidth, bodyBottom;
    private int scroll, maxScroll;
    private List<Paragraph> letter;
    private class_5489 invite;
    private class_4185 qr, github;

    SupportScreen(class_437 parent, int scene) {
        super(class_2561.method_43470(TITLE));
        this.parent = parent;
        this.scene = scene;
    }

    private class_4185 button(String label, int x, int y, int w, int h, int accent, String icon,
                             class_4185.class_4241 action) {
        var button = class_4185.method_46430(class_2561.method_43470(label), action)
                .method_46434(x, y, w, h).method_46431();
        MenuArt.style(button, accent, false, icon);
        return method_37063(button);
    }

    private Paragraph paragraph(String text, int color) {
        int available = columnX - left - 26;
        return new Paragraph(class_5489.method_30890(field_22793, class_2561.method_43470(text), available), color);
    }

    @Override
    protected void method_25426() {
        if (enlarged != null) {
            button("返回", field_22789 / 2 - 40, field_22790 - 25, 80, 18, MenuArt.GOLD, "arrow-left",
                    b -> method_25419());
            return;
        }
        width = Math.min(566, field_22789 - 12);
        height = Math.min(352, field_22790 - 12);
        left = (field_22789 - width) / 2;
        top = (field_22790 - height) / 2;
        columnWidth = Math.clamp(width * 30 / 100, 108, 156);
        columnX = left + width - columnWidth - 24;
        invite = class_5489.method_30890(field_22793, class_2561.method_43470(INVITE), width - 24);
        bodyBottom = top + height - 51 - invite.method_30887() * INVITE_LINE;
        letter = List.of(
                paragraph("嗨，旅人！谢谢大家游玩我们创作的整合包《云游四海》。", MenuArt.GOLD),
                paragraph("如果在赶路的时候，你曾为一棵黄金树停下过脚步，或是顺着长城和村间小路不知不觉多走了几千格，那我们花这么多心思做这个世界，就觉得很值了。", MenuArt.INK),
                paragraph("其实包里有很多内容并不是拿现成模组凑出来的。为了做出心里那种“山水相连、有路可走”的远行感，"
                        + "像你路上见到的黄金树、圣名之城、万里长城，连起村落的河流与道路，还有背后几十个防崩溃、稳帧率的补丁，"
                        + "都是我们自己动手写或深度改出来的模组。目前这些模组我们也已经在 GitHub（My World - Traveling the World）上开源了，感兴趣的朋友随时可以去看看。", MenuArt.INK),
                paragraph("一路做下来，靠的都是为爱发电。只是平时要维护这么多模组代码、查报错、一点点抠跑图卡顿，写代码时确实很依赖 AI 开发。时间久了，手头确实有点吃力。", MenuArt.INK),
                paragraph("要是你在这片世界里玩得开心，手头也正好宽裕，欢迎请我喝杯奶茶，帮我分担一点订阅费。", MenuArt.INK),
                paragraph("当然，量力而行就好，手头紧的朋友千万别勉强。哪怕不赞助，你能来群里晒一张路上的风景，或者遇到问题时帮我们反馈个 Bug，对我们来说也是实打实的支持。"
                        + "不管有没有赞助，这个包和这些模组我们都会一直做下去、更下去。", MenuArt.GOLD),
                paragraph("祝路上总有好风景，我们下次更新见！", MenuArt.FAINT));
        int contentHeight = -4;
        for (var part : letter) contentHeight += part.text.method_30887() * LINE + 4;
        maxScroll = Math.max(0, contentHeight - (bodyBottom - top - 46));
        scroll = Math.min(scroll, maxScroll);
        button("×", left + width - 21, top + 5, 16, 16, MenuArt.GOLD, null, b -> method_25419());
        github = button("GitHub", columnX - 70, top + 12, 58, 18, JADE, "arrow-up-right",
                b -> class_156.method_668().method_673(GITHUB));
        setupMethods();
        setupGroup();
    }

    private void setupMethods() {
        int side = Math.min(columnWidth, bodyBottom - top - 70);
        int y = top + (bodyBottom - top - side - 58) / 2;
        for (int i = 0; i < METHODS.size(); i++) {
            Picture method = METHODS.get(i);
            int x = columnX + i * columnWidth / METHODS.size();
            int end = columnX + (i + 1) * columnWidth / METHODS.size();
            tabs[i] = button(method.name, x, y, end - x - 1, 17, MenuArt.GOLD, null, b -> select(method));
        }
        qr = class_4185.method_46430(class_2561.method_43470("放大二维码"),
                b -> show(selected, false)).method_46434(columnX + (columnWidth - side) / 2, y + 21, side, side).method_46431();
        select(selected);
        method_25429(qr);
        int captionY = qr.method_55443() + 3;
        button("查看原图", columnX + columnWidth - 45, captionY, 45, 14, MenuArt.GOLD, null, b -> show(selected, true));
        button("打开爱发电主页", columnX, captionY + 17, columnWidth, 18, 0xffcebaff, "arrow-up-right",
                b -> class_156.method_668().method_673(AFDIAN));
    }

    private void select(Picture method) {
        selected = method;
        for (int i = 0; i < tabs.length; i++) {
            MenuArt.style(tabs[i], MenuArt.GOLD, METHODS.get(i) == selected);
        }
        qr.method_25355(class_2561.method_43470("点击放大" + selected.name + "二维码"));
        qr.method_47400(class_7919.method_47407(qr.method_25369()));
    }

    private void setupGroup() {
        int y = top + height - 27;
        int step = Math.min(105, (width - 24) / 4);
        int x = left + width / 2 - 2 * step;
        button("复制群号", x, y, step - 3, 18, JADE, "copy", b -> {
            field_22787.field_1774.method_1455(GROUP);
            b.method_25355(class_2561.method_43470("已复制"));
        });
        button("扫码加群", x + step, y, step - 3, 18, JADE, null, b -> show(GROUP_CODE, false));
        button("加入群聊", x + step * 2, y, step - 3, 18, JADE, "arrow-up-right",
                b -> class_156.method_668().method_673(JOIN));
        button("返回主菜单", x + step * 3, y, step - 3, 18, MenuArt.GOLD, "arrow-left", b -> method_25419());
    }

    private void show(Picture picture, boolean original) {
        enlarged = picture;
        poster = original;
        method_41843();
    }

    @Override
    public void method_25419() {
        if (enlarged == null) field_22787.method_1507(parent);
        else show(null, false);
    }

    @Override
    public boolean method_25402(double x, double y, int mouseButton) {
        if (mouseButton == 0 && (enlarged != null || x < left || x >= left + width || y < top || y >= top + height)) {
            method_25419();
            return true;
        }
        return super.method_25402(x, y, mouseButton);
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        if (enlarged != null || maxScroll == 0 || vertical == 0) return false;
        scroll = Math.clamp(scroll + (vertical < 0 ? 3 : -3) * LINE, 0, maxScroll);
        return true;
    }

    @Override
    public boolean method_25404(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_PAGE_UP) {
            return method_25401(0, 0, 0, key == GLFW.GLFW_KEY_PAGE_DOWN ? -1 : 1);
        }
        return super.method_25404(key, scan, modifiers);
    }

    @Override
    public void method_25420(class_332 g, int mouseX, int mouseY, float delta) {
        MenuArt.scene(g, field_22789, field_22790, scene);
        g.method_25294(0, 0, field_22789, field_22790, 0xb0030b13);
        if (enlarged != null) {
            drawLarge(g);
            return;
        }
        MenuArt.panel(g, left, top, width, height, MenuArt.GOLD);
        drawLetter(g);
        drawCode(g, mouseX, mouseY);
        MenuArt.text(g, selected.name + "扫码", columnX, qr.method_55443() + 6, MenuArt.INK);
        g.method_25294(left + 12, bodyBottom, left + width - 12, bodyBottom + 1, 0x699bdfd3);
        MenuArt.text(g, "云游四海交流群  QQ 群号：" + GROUP, left + 12, bodyBottom + 5, JADE);
        invite.method_30896(g, left + 12, bodyBottom + 17, INVITE_LINE, MenuArt.INK);
    }

    private void drawCode(class_332 g, int mouseX, int mouseY) {
        int x = qr.method_46426(), y = qr.method_46427(), side = qr.method_25368();
        selected.code(g, x, y, side);
        if (qr.method_25405(mouseX, mouseY) || qr.method_25370()) {
            g.method_49601(x - 1, y - 1, side + 2, side + 2, MenuArt.GOLD);
            method_47414(qr.method_51254().method_47405(field_22787));
        }
    }

    private void drawLetter(class_332 g) {
        int x = left + 12;
        MenuArt.image(g, "support/cup", x, top + 9, 24, 24);
        var matrices = g.method_51448();
        float scale = Math.min(1.5f, (github.method_46426() - x - 34f) / MenuControls.width(TITLE));
        matrices.method_22903();
        matrices.method_22904(x + 30, top + 21 - 4 * scale, 0);
        matrices.method_22905(scale, scale, 1);
        MenuArt.text(g, TITLE, 0, 0, MenuArt.GOLD);
        matrices.method_22909();
        g.method_25294(x, top + 36, columnX - 12, top + 37, 0x68f1cf89);
        int start = top + 42, end = bodyBottom - 4;
        g.method_44379(x, start, columnX - 10, end);
        int y = start - scroll;
        for (var part : letter) {
            part.text.method_30896(g, x, y, LINE, part.color);
            y += part.text.method_30887() * LINE + 4;
        }
        g.method_44380();
        if (maxScroll > 0) {
            int thumb = (end - start) * (end - start) / (end - start + maxScroll);
            int thumbY = start + (end - start - thumb) * scroll / maxScroll;
            g.method_25294(columnX - 9, start, columnX - 7, end, 0x35f1cf89);
            g.method_25294(columnX - 9, thumbY, columnX - 7, thumbY + thumb, MenuArt.GOLD);
        }
    }

    private void drawLarge(class_332 g) {
        int available = field_22790 - 56;
        String caption = enlarged == GROUP_CODE ? "云游四海交流群  ·  QQ " + GROUP : enlarged.name + "扫码赞助";
        MenuArt.center(g, caption, field_22789 / 2, 7, MenuArt.INK);
        if (poster) {
            double scale = Math.min((field_22789 - 16.0) / enlarged.width, (double) available / enlarged.height);
            int w = (int) Math.round(enlarged.width * scale);
            int h = (int) Math.round(enlarged.height * scale);
            g.method_25293(enlarged.texture, (field_22789 - w) / 2, 20 + (available - h) / 2, w, h,
                    0, 0, enlarged.width, enlarged.height, enlarged.width, enlarged.height);
        } else {
            int side = Math.min(field_22789 - 16, available);
            enlarged.code(g, (field_22789 - side) / 2, 20 + (available - side) / 2, side);
        }
    }
}
