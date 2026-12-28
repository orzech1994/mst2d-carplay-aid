/* Taken from https://github.com/tetesh/mst2-delphi-mod (commit 77d49a3, src/mod-menu/java/de/vw/mib/modmenu/NativeModMenu.java) and CHANGED for this project.
 * Required Notice: Copyright (c) 2026 tetesh (https://github.com/tetesh)
 * Licence of this file: PolyForm Noncommercial 1.0.0 (see ../../../../LICENSES); NOT the MIT licence of the rest of this repository.
 * Changes: see ../../../../README.md. */
package mst2.eu.menu;

import de.vw.mib.animation.easing.EasingParams;
import de.vw.mib.cio.CioActionParameters;
import de.vw.mib.cio.CioDispatcher;
import de.vw.mib.cio.CioExecutor;
import de.vw.mib.cio.CioFactory;
import de.vw.mib.cio.ContentInformationObject;
import de.vw.mib.desktop.internal.DesktopManagerImpl;
import de.vw.mib.configuration.ConfigurationManager;
import de.vw.mib.event.dispatcher.FrameworkEventDispatcher;
import de.vw.mib.graphics.Color;
import de.vw.mib.graphics.Graphics3D;
import de.vw.mib.graphics.Insets;
import de.vw.mib.graphics.Rectangle;
import de.vw.mib.graphics.drawable.image.ImageDrawable;
import de.vw.mib.graphics.font.FontAttribs;
import de.vw.mib.graphics.image.BufferImage;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.graphics.image.ImageManager;
import de.vw.mib.graphics.image.ScaleImage;
import de.vw.mib.widgets.AbstractTemplateList;
import de.vw.mib.widgets.AbstractWidget;
import de.vw.mib.widgets.Button;
import de.vw.mib.widgets.DynamicImage;
import de.vw.mib.widgets.FlowList;
import de.vw.mib.widgets.ListItem;
import de.vw.mib.widgets.Scrollbar;
import de.vw.mib.widgets.StaticImage;
import de.vw.mib.widgets.TextArea;
import de.vw.mib.widgets.View;
import de.vw.mib.widgets.WidgetList;
import de.vw.mib.widgets.controller.DefaultListItemController;
import de.vw.mib.widgets.controller.DefaultPushButtonController;
import de.vw.mib.widgets.controller.DefaultWidgetListController;
import de.vw.mib.widgets.event.OutEventAdapter;
import de.vw.mib.widgets.event.ViewChangedListener;
import de.vw.mib.widgets.interfaces.WidgetCloneFactory;
import de.vw.mib.widgets.interfaces.WidgetCloneable;
import de.vw.mib.widgets.internal.ServiceManager;
import de.vw.mib.widgets.list.ListValidationControl;
import de.vw.mib.widgets.models.AbstractButtonModel;
import de.vw.mib.widgets.models.AbstractTextModel;
import de.vw.mib.widgets.models.ButtonModel;
import de.vw.mib.widgets.models.ContainerModel;
import de.vw.mib.widgets.models.ListItemModel;
import de.vw.mib.widgets.models.StaticImageModel;
import de.vw.mib.widgets.models.TextAreaModel;
import de.vw.mib.widgets.models.TemplateListModel;
import de.vw.mib.widgets.models.ViewModel;
import de.vw.mib.widgets.models.WidgetModel;
import de.vw.mib.widgets.models.WidgetListModel;
import de.vw.mib.widgets.ui.AbstractWidgetUI;
import de.vw.mib.widgets.ui.ButtonUI;
import de.vw.mib.widgets.ui.ListItemUI;
import de.vw.mib.widgets.ui.StaticImageUI;
import de.vw.mib.widgets.ui.TextAreaUI;
import de.vw.mib.widgets.ui.WidgetListUI;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Locale;
import mst2.eu.cluster.EggShow;
import mst2.eu.cluster.MenuBridge;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;

/** Extends the active MU0879 Grid or FlowList using its existing list and widget factory. */
final class NativeModMenu implements ViewChangedListener {
    static final String TITLE = "CarPlay AID";
    private static final String INTENT_CLASS = "Mst2EuMenuAction";
    private static final int ROW_HEIGHT = StockSettingsStyle.ROW_HEIGHT;
    private static final int ROW_STEP = ROW_HEIGHT + StockSettingsStyle.ROW_SPACING;
    private static final int ROW_WIDTH = StockSettingsStyle.ROW_WIDTH;
    private static final int TEXT_X = 24;            // the measures of the settings of the radio, the same as in the app AirPlay
    private static final int LIST_Y = 63;
    private static final int KEY_SIZE = 61;
    private static final int TITLE_WIDTH = 671;
    private static final int VALUE_WIDTH = 240;
    private static final Color TRANSPARENT = new Color(0);
    private static final Color HEADER = new Color(0xfff0f1f3);
    private static final Color SOFT = new Color(0xffcccccc);
    private static final Color PLATE = new Color(0xff8e8f91);
    private static final Color WARNING = new Color(0xffe6be83);
    /** Every font of the radio's own pages has this style: the letters are drawn without the instructions inside the font. Without it the strokes come out thin and thick by turns (seen in the car). */
    private static final int FONT_STYLE = 65536;
    private static Method registerChildren;

    private final Desktop host;
    private final DesktopManagerImpl desktop;
    private final ViewModel root;
    private final AbstractTemplateList list;
    private final WidgetModel[] stockItems;
    private final WidgetModel[] nativeItems;
    private final ListItemModel itemTemplate;
    private final Button buttonTemplate;
    private final StockSettingsStyle settingsStyle;
    private final Image[] entryIconStates;
    private final ModItem entry;
    private final WidgetCloneFactory stockFactory;
    private final WidgetCloneFactory cloneFactory;
    private final ArrayList clones = new ArrayList();
    private WidgetModel[] menuChildren;
    private WidgetModel[] pageChildren;
    private final ArrayList history = new ArrayList();
    private MenuInformation.Snapshot snapshot;
    private MenuSettings settings;
    private String observedApplyState;
    private Page page;
    private String language;
    private String locale;

    private boolean detaching;
    private int releaseTries;
    private boolean listenerAttached;
    private boolean entryDisposed;
    private boolean listRestorePending;
    private boolean pageRestorePending;
    private String closeReason;
    private volatile Object openToken;
    private EggShow eggShow;
    private long versionTap;
    private int versionTaps;
    private int partsKnown;

    static final class Desktop {
        private final BundleContext context;
        private final FrameworkEventDispatcher queue;
        private DesktopManagerImpl desktop;
        private ServiceReference desktopReference;
        private ServiceReference dispatcherReference;
        private CioDispatcher dispatcher;
        private ContentInformationObject action;
        private NativeModMenu active;
        private ViewModel failedView;
        private volatile NativeModMenu visiblePage;
        private MenuSettings interruptedSettings;

        Desktop(BundleContext context, FrameworkEventDispatcher queue) {
            this.context = context;
            this.queue = queue;
        }

        void refresh() {
            if (desktop == null) {
                ServiceReference reference = context.getServiceReference("de.vw.mib.desktop.DesktopManager");
                if (reference == null) {
                    return;
                }
                Object service = context.getService(reference);
                if (!(service instanceof DesktopManagerImpl)) {
                    if (service != null) {
                        release(context, reference);
                    }
                    return;
                }
                desktopReference = reference;
                desktop = (DesktopManagerImpl) service;
            }
            ViewModel root = desktop.isSkinChanging() ? null : menuView(desktop);
            if (active != null) {
                if (active.detaching || root != active.root) {
                    detachActive();
                } else if (active.closeReason != null) {
                    active.closeMenu(active.closeReason);
                } else {
                    active.refreshSaveState();
                }
            }
            if (root != failedView) {
                failedView = null;
            }
            if (root != null && active == null && root != failedView) {
                install(root);
            }
        }

        void retire() {
            detachActive();
        }

        void menuKeyPressed() {
            final NativeModMenu page = visiblePage;
            if (page == null) {
                return;
            }
            final Object token = page.openToken;
            enqueue(new Runnable() {
                public void run() {
                    if (visiblePage == page && page.openToken == token) {
                        page.requestExit("menu");
                    }
                }
            });
        }

        void enqueue(final Runnable work) {
            try {
                queue.invoke(new Runnable() {
                    public void run() {
                        try {
                            work.run();
                        } catch (RuntimeException error) {
                            pageFailed(error);
                        } catch (LinkageError error) {
                            pageFailed(error);
                        }
                    }
                });
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("MAIN_QUEUE_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("MAIN_QUEUE_FAILED", error);
            }
        }

        private void pageFailed(Throwable error) {
            MenuDiagnostics.failure("PAGE_FAILED", error);
            if (active != null) {
                failedView = active.root;
                detachActive();
            }
        }

        private void detachActive() {
            if (active == null) {
                return;
            }
            try {
                active.detach();
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("ENTRY_DETACH_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("ENTRY_DETACH_FAILED", error);
            }
        }

        private boolean registerAction() {
            if (action != null) {
                return action.isRegistered();
            }
            ServiceReference factoryRef = context.getServiceReference("de.vw.mib.cio.CioFactory");
            ServiceReference dispatchRef = context.getServiceReference("de.vw.mib.cio.CioDispatcher");
            if (factoryRef == null || dispatchRef == null) {
                return false;
            }
            Object factory = context.getService(factoryRef);
            Object candidate = null;
            try {
                candidate = context.getService(dispatchRef);
                if (!(factory instanceof CioFactory) || !(candidate instanceof CioDispatcher)) {
                    return false;
                }
                ContentInformationObject registered = ((CioFactory) factory).createCio(TITLE, "")
                        .setCioName("mod-menu").setCioIntentName("open")
                        .register(INTENT_CLASS, "Open", new CioExecutor() {
                            public boolean onCioIntentRegistration(ContentInformationObject value) {
                                return CioExecutor.ALLOW_REGISTRATION;
                            }

                            public void execute(ContentInformationObject value, CioActionParameters args) {
                                if (value == action && active != null) {
                                    try {
                                        active.openMenu();
                                    } catch (RuntimeException error) {
                                        pageFailed(error);
                                    } catch (LinkageError error) {
                                        pageFailed(error);
                                    }
                                }
                            }
                        });
                if (registered == null || !registered.isRegistered()) {
                    return false;
                }
                action = registered;
                dispatcher = (CioDispatcher) candidate;
                dispatcherReference = dispatchRef;
                return true;
            } finally {
                if (factory != null) {
                    release(context, factoryRef);
                }
                if (candidate != null && dispatcherReference != dispatchRef) {
                    release(context, dispatchRef);
                }
            }
        }

        private void install(ViewModel root) {
            MenuView found = MenuView.find(desktop);
            if (found == null) {
                return;
            }
            String view = found.name;
            String listName = "Sgm".equals(view) ? "WidgetList" : "Fds".equals(view) ? "FlowList 2" : "FlowList";
            AbstractTemplateList list = findMenuList(root, listName);
            if (list == null || list.isDynamic() || list.get_itemCount() == 0) {
                return;
            }
            NativeModMenu menu = null;
            ConfigurationManager configuration = ServiceManager.configurationManager;
            if (configuration == null) {
                return;
            }
            String skinBuild = configuration.getSkinBuildHmiSoftwareVersion();
            boolean skin0879 = "B".concat(MenuInformation.HMI_0879).equals(skinBuild);
            if (!skin0879) return;
            SkinResources resources = SkinResources.forId(configuration.getCurrentSkinId());
            if (resources == null) {
                return;
            }
            try {
                // HMI115 has a verified generated resource table. HMI120
                // takes its launcher styling from the active stock item.
                StockSettingsStyle style = skin0879
                        ? StockSettingsStyle.from(found.handler, resources) : null;
                if (root.get_width() != 800 || root.get_height() != 480 || !registerAction()) {
                    return;
                }
                menu = new NativeModMenu(this, desktop, root, list, style);
                active = menu;
                int stockEnabled = list.get_itemCount();
                list.setWidgetCloneFactory(menu.cloneFactory);
                menu.replaceListChildren(menu.nativeItems);
                int nativeIndex = list instanceof FlowList
                        ? ((FlowList) list).getAbsIndexByEnabledIndex(stockEnabled) : stockEnabled;
                if (list.get_itemCount() != stockEnabled + 1
                        || list.getItemMaster(nativeIndex) != menu.entry) {
                    throw new IllegalStateException("mod item did not append to the stock list");
                }
                menu.listenerAttached = true;
                root.addViewChangedListener(menu);
                root.repaint();
                MenuDiagnostics.log("ENTRY_ATTACHED", view);
            } catch (Exception error) {
                entryFailed(root, menu, error);
            } catch (LinkageError error) {
                entryFailed(root, menu, error);
            }
        }

        private void entryFailed(ViewModel root, NativeModMenu menu, Throwable error) {
            failedView = root;
            MenuDiagnostics.failure("ENTRY_FAILED", error);
            if (menu != null) {
                detachActive();
            }
        }

        void shutdown() {
            try {
                // Retry a failed widget restoration once while the original
                // services are still available. Normal refresh has been stopped.
                detachActive();
                detachActive();
            } finally {
                try {
                    if (action != null) {
                        action.unregister();
                    }
                } catch (RuntimeException error) {
                    MenuDiagnostics.failure("CIO_UNREGISTER_FAILED", error);
                } catch (LinkageError error) {
                    MenuDiagnostics.failure("CIO_UNREGISTER_FAILED", error);
                } finally {
                    action = null;
                    release(context, dispatcherReference);
                    release(context, desktopReference);
                }
            }
        }
    }

    static void release(BundleContext context, ServiceReference reference) {
        if (reference != null) {
            try {
                context.ungetService(reference);
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("SERVICE_RELEASE_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("SERVICE_RELEASE_FAILED", error);
            }
        }
    }

    private static ViewModel menuView(DesktopManagerImpl desktop) {
        // changed: the layer of the main menu itself is asked, not the highest one (MenuView)
        MenuView view = MenuView.find(desktop);
        ViewModel root = view == null ? null : view.handler.getView();
        return root != null && root.is_activated() && root.is_visible() ? root : null;
    }

    private static AbstractTemplateList findMenuList(WidgetModel widget, String listName) {
        if ((widget instanceof WidgetList || widget instanceof FlowList)
                && listName.equals(widget.get_name())) {
            return (AbstractTemplateList) widget;
        }
        if (widget instanceof ContainerModel) {
            WidgetModel[] children = ((ContainerModel) widget).getChildren();
            for (int i = 0; i < children.length; i++) {
                AbstractTemplateList found = findMenuList(children[i], listName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private NativeModMenu(Desktop host, DesktopManagerImpl desktop, ViewModel root,
            AbstractTemplateList list, StockSettingsStyle style) {
        this.host = host;
        this.desktop = desktop;
        this.root = root;
        this.list = list;
        this.settingsStyle = style;
        stockItems = list.getChildren();

        ListItemModel template = null;
        int insertion = -1;
        for (int index = 0; index < stockItems.length; index++) {
            WidgetModel item = stockItems[index];
            if (item instanceof ListItemModel) {
                insertion = index + 1;
                if (TITLE.equals(item.get_name())) {
                    throw new IllegalStateException("duplicate mod item");
                }
                if (template == null || "Settings".equals(item.get_name())
                        || "ListItemSetup".equals(item.get_name())) {
                    template = (ListItemModel) item;
                }
            }
        }
        if (template == null) {
            throw new IllegalStateException("stock menu has no item template");
        }
        itemTemplate = template;
        buttonTemplate = findButton(template);
        if (buttonTemplate == null) {
            throw new IllegalStateException("stock item has no Button");
        }
        stockFactory = list.getWidgetCloneFactory();
        if (stockFactory == null) {
            throw new IllegalStateException("stock menu has no widget clone factory");
        }
        entryIconStates = loadEntryIconStates(buttonTemplate, list instanceof FlowList);
        entry = new ModItem();
        entry.init(root);
        entry.activate();

        // The skin factory only recognizes its own generated CloneData. The list still
        // controls clone count, parent, init/activate, layout and normal deactivation.
        cloneFactory = new Factory() {
            public WidgetCloneable createWidgetCloneable(WidgetCloneable master) {
                if (master != entry) {
                    return stockFactory.createWidgetCloneable(master);
                }
                ModItem clone = new ModItem();
                clones.add(clone);
                return clone;
            }

            public void destroyWidgetCloneable(WidgetCloneable clone) {
                if (clones.remove(clone)) {
                    ((ModItem) clone).setParent(null);
                } else {
                    stockFactory.destroyWidgetCloneable(clone);
                }
            }

            public void run() {
                if (!detaching) detach();
            }
        };

        nativeItems = new WidgetModel[stockItems.length + 1];
        System.arraycopy(stockItems, 0, nativeItems, 0, insertion);
        nativeItems[insertion] = entry;
        System.arraycopy(stockItems, insertion, nativeItems, insertion + 1,
                stockItems.length - insertion);
    }

    private final class ModItem extends ListItem {
        private final TextArea caption;
        private final DefaultListItemController controller;
        private final OutEventAdapter listener = new OutEventAdapter() {
            public void outListItemEventFired(String name, int absoluteIndex, int actionIndex,
                    int destinationIndex, int dropDownIndex, String sender, long objectId) {
                if ("buttonReleased".equals(name)) {
                    host.enqueue(new Runnable() {
                        public void run() {
                            if (host.active == NativeModMenu.this && !detaching && pageChildren == null
                                    && menuView(desktop) == root
                                    && host.action != null && host.action.isRegistered()) {
                                host.dispatcher.dispatch(host.action);
                            }
                        }
                    });
                }
            }
        };

        ModItem() {
            geometry(this, TITLE, itemTemplate.get_x(), itemTemplate.get_y(),
                    itemTemplate.get_width(), itemTemplate.get_height());
            // The common widget initializer omits the transform fields set by skin code.
            set_scalingX(1.0f);
            set_scalingY(1.0f);
            set_scalingZ(1.0f);
            if (list instanceof FlowList) {
                // FlowList remaps release coordinates using the touched item's perspective.
                set_projectionFOV(itemTemplate.get_projectionFOV());
                set_projectionNear(itemTemplate.get_projectionNear());
                set_projectionFar(itemTemplate.get_projectionFar());
                set_projectionType(itemTemplate.get_projectionType());
            }
            setUI(new ListItemUI());
            set_selectable(true);
            controller = new DefaultListItemController();
            setController(controller);
            Button button = styledEntryButton(buttonTemplate, list instanceof FlowList);
            caption = (TextArea) button.getChild(button.getChildCount() - 1);
            set_selectedButtonRefs(new AbstractButtonModel[] {button});
            setChildren(new WidgetModel[] {button});
        }

        public void init(ViewModel view) {
            super.init(view);
            caption.set_text(TITLE);
            controller.addOutEventListener(listener);
        }

        public void deInit() {
            controller.removeOutEventListener(listener);
            super.deInit();
        }
    }

    private void replaceListChildren(WidgetModel[] children) throws Exception {
        if (registerChildren == null) {
            Class owner = Class.forName("de.vw.mib.widgets.AbstractTemplateList");
            registerChildren = owner.getDeclaredMethod("registerListItemChangedHandler",
                    new Class[] {children.getClass()});
            registerChildren.setAccessible(true);
        }
        list.setChildren(children);
        registerChildren.invoke(list, new Object[] {children});
        list.validateListImmediately(ListValidationControl.INVALID_LIST_LUT
                | ListValidationControl.INVALID_LIST_VIEWPORT
                | ListValidationControl.INVALID_LIST_NO_ANIMATIONS);
    }

    private static Button findButton(WidgetModel widget) {
        if (widget instanceof Button) {
            return (Button) widget;
        }
        if (widget instanceof ContainerModel) {
            WidgetModel[] children = ((ContainerModel) widget).getChildren();
            for (int i = 0; i < children.length; i++) {
                Button button = findButton(children[i]);
                if (button != null) {
                    return button;
                }
            }
        }
        return null;
    }

    private Button styledEntryButton(Button style, boolean flow) {
        int width = style.get_width();
        int height = style.get_height();
        Button button = pushButton(TITLE, style.get_x(), style.get_y(), width, height);
        StaticImage background = copyImage(style.get_imageBackgroundRef(), false, width, height);
        StaticImage icon = copyImage(style.get_imageStateRef(),
                entryIconStates != style.get_imagesState(), width, height);
        StaticImage secondary = copyImage(style.get_imageStateSecondaryRef(), false, width, height);
        StaticImage foreground = copyImage(style.get_imageForegroundRef(), false, width, height);
        button.set_imageBackgroundRef(background);
        button.set_imageStateRef(icon);
        button.set_imageStateSecondaryRef(secondary);
        button.set_imageForegroundRef(foreground);
        button.set_imagesBackground(style.get_imagesBackground());
        button.set_colorsBackground(style.get_colorsBackground());
        button.set_imagesState(entryIconStates);
        button.set_imagesStateSecondary(style.get_imagesStateSecondary());
        button.set_imageStateColors(style.get_imageStateColors());
        button.set_imagesForeground(style.get_imagesForeground());
        button.set_colorsForeground(style.get_colorsForeground());
        button.set_glowColors(style.get_glowColors());
        button.set_textGlowColors(style.get_textGlowColors());
        button.set_easingStates(style.get_easingStates());

        TextArea title = launcherCaption(style, width, height, flow);
        WidgetModel[] children = new WidgetModel[] {background, icon, secondary, foreground, title};
        int count = 0;
        for (int i = 0; i < children.length; i++) {
            if (children[i] != null) {
                children[count++] = children[i];
            }
        }
        WidgetModel[] owned = new WidgetModel[count];
        System.arraycopy(children, 0, owned, 0, count);
        button.setChildren(owned);
        return button;
    }

    private static TextArea launcherCaption(Button style, int width, int height, boolean flow) {
        TextAreaModel[] refs = style.get_textAreaRefs();
        TextAreaModel stock = null;
        if (refs != null) {
            for (int i = 0; i < refs.length; i++) {
                if (refs[i] != null && refs[i].get_font() != null
                        && refs[i].get_font().getSize() > 0) {
                    stock = refs[i];
                    break;
                }
            }
        }
        // The complete project name fits on one line at these measured sizes.
        int maxSize = flow ? 25 : 19;
        int y = height - 31;
        int captionHeight = 31;
        FontAttribs font;
        if (stock == null) {
            font = pageFont(maxSize);
        } else {
            font = new FontAttribs(stock.get_font());
            font.setSize(Math.min(font.getSize(), maxSize));
            if (stock.get_y() >= 0 && stock.get_height() > 0
                    && stock.get_y() + stock.get_height() <= height) {
                y = stock.get_y();
                captionHeight = stock.get_height();
            }
        }
        TextArea title = textArea(0, y, width, captionHeight, font.getSize(), new Color(0), true);
        title.set_font(font);
        if (stock != null) {
            title.set_colorForeground(stock.get_colorForeground());
            title.set_alignmentVertical(stock.get_alignmentVertical());
        }
        MenuDiagnostics.log("ENTRY_FONT", new StringBuffer(flow ? "FlowList" : "Grid")
                .append(" stock=").append(stock == null ? "missing" : stock.get_font().toString())
                .append(" chosen=").append(font.toString()).toString());
        return title;
    }

    private static Image[] loadEntryIconStates(Button style, boolean flow) {
        Image[] stock = style.get_imagesState();
        ImageManager manager = ServiceManager.imageManager;
        if (stock == null || style.get_imageStateRef() == null || manager == null) {
            throw new IllegalStateException("missing menu icon service or template");
        }
        String filename = flow ? "mst2-delphi-mod-flow.png" : "mst2-delphi-mod-grid.png";
        ScaleImage resource = new ScaleImage(filename, new Insets(), ScaleImage.SCALEMODE_NOSCALE_CENTER);
        StringBuffer details = new StringBuffer(filename);
        StaticImageModel template = style.get_imageStateRef();
        details.append(" stock=").append(template.get_width()).append("x").append(template.get_height())
                .append(" canvas=").append(style.get_width()).append("x").append(style.get_height());
        try {
            // Validate through the same cached skin lookup used by StaticImageUI.
            BufferImage decoded = manager.getImageFromCurrentSkin(resource);
            if (decoded == null) {
                details.append(" decoded=null");
            } else {
                details.append(" decoded=").append(decoded.getWidth()).append("x").append(decoded.getHeight());
                if (decoded.getWidth() == style.get_width() && decoded.getHeight() == style.get_height()) {
                    Image image = new Image(resource);
                    Image[] states = new Image[stock.length];
                    for (int i = 0; i < stock.length; i++) {
                        if (stock[i] != null) {
                            states[i] = image;
                        }
                    }
                    logIcon("ICON_LOADED", details);
                    return states;
                }
            }
        } catch (IOException absent) {
            details.append(" error=").append(absent.getClass().getName());
        } catch (RuntimeException unavailable) {
            details.append(" error=").append(unavailable.getClass().getName());
        }
        // changed: this project installs no pictures into the skin folders; the entry then shows the icon of the stock template item
        logIcon("ICON_STOCK", details);
        return stock;
    }

    private static void logIcon(String state, StringBuffer details) {
        MenuDiagnostics.log(state, details.toString());
    }

    private static StaticImage copyImage(StaticImageModel source, boolean fullCanvas,
            int width, int height) {
        if (source == null) {
            return null;
        }
        StaticImage image = new StaticImage();
        // The skin initializer retains the Color objects themselves, including dynamic colors.
        image.init(source.is_activated(), source.get_alpha(), source.is_availableInVariant(),
                source.get_blendColor(), source.get_blendMode(), source.get_color(),
                source.is_colorEnabled(), source.get_easing(), source.is_enabled(),
                source.get_glowColor(), source.get_glowType(), source.is_glowVisible(),
                source.get_gradient(), source.get_gradientColors(),
                fullCanvas ? height : source.get_height(), source.get_image(),
                source.is_layoutable(), source.get_name(), source.get_targetId(),
                source.get_touchInsets(), source.is_visible(),
                fullCanvas ? width : source.get_width(), fullCanvas ? 0 : source.get_x(),
                fullCanvas ? 0 : source.get_y());
        image.setUI(new StaticImageUI());
        return image;
    }

    private static final class Page {
        final String id;
        final String label;
        final String[] item;
        int scrollPosition;

        Page(String id, String label, String[] item) {
            this.id = id;
            this.label = label;
            this.item = item;
        }
    }

    private void openMenu() {
        if (detaching || pageChildren != null || menuView(desktop) != root) {
            return;
        }
        ConfigurationManager configuration = ServiceManager.configurationManager;
        locale = configuration == null ? null : configuration.getCurrentGuiLanguage();
        snapshot = MenuInformation.read();
        if (host.interruptedSettings != null) {
            settings = host.interruptedSettings;
            host.interruptedSettings = null;
        } else {
            settings = MenuSettings.open(snapshot);
        }
        observedApplyState = settings.applyState();
        menuChildren = root.getChildren();
        page = new Page(MenuCatalog.ROOT, MenuCatalog.title(MenuCatalog.ROOT), null);
        renderPage();
        openToken = new Object();
        host.visiblePage = this;
    }

    private String text(String key) {
        return MenuCatalog.text(key, language);
    }

    private String displayValue(String[] item) {
        String actual = settings.get(item[3]);
        return actual == null ? text("ui.no_data") : text(key("choice.", actual));
    }

    private boolean saving() {
        return settings.busy();
    }

    private void refreshSaveState() {
        if (pageChildren == null || closeReason != null || settings == null || menuView(desktop) != root) {
            return;
        }
        String state = settings.applyState();
        if (!state.equals(observedApplyState)) {
            observedApplyState = state;
            renderPage();
        }
    }

    private void renderPage() {
        endEgg();
        if (pageChildren != null) {
            for (int i = 0; i < pageChildren.length; i++) {
                if (pageChildren[i] instanceof PageList) {
                    PageList previous = (PageList) pageChildren[i];
                    previous.owner.scrollPosition = previous.getValue();
                }
            }
        }
        language = MenuCatalog.language(settings.get("settings.language"), locale);
        final ArrayList widgets = new ArrayList();
        WidgetModel[] replacement;
        EggPicture egg = null;
        try {
            int width = root.get_width();
            int height = root.get_height();
            if (EGG.equals(page.id)) {
                egg = renderEgg(widgets, width, height);
            } else {
                boolean help = "help".equals(page.id);
                boolean confirm = "confirm".equals(page.id);
                frame(widgets, text(page.label), !help && !confirm && page.item == null && !MenuService.detailPage(page.id), width, height);
                if (confirm) {
                    renderConfirm(widgets, width, height);
                } else if (help) {
                    renderHelp(widgets, height);
                } else if (MenuService.detailPage(page.id)) {
                    renderStatus(widgets, width, height);
                } else {
                    int bottom = height;
                    if (settings.isDirty()) {      // like the pages of the radio: nothing to save, no keys for it
                        bottom -= ROW_HEIGHT;
                        plateKey(widgets, "Save", text("ui.save"), 0, bottom, width / 2, new Runnable() { public void run() { apply(); } });
                        plateKey(widgets, "Discard", text("ui.discard"), width / 2, bottom, width / 2, new Runnable() {
                            public void run() {
                                settings.discard();
                                renderPage();
                            }
                        });
                    }
                    bottom = renderError(widgets, width, bottom);
                    if (page.item != null) renderChoices(widgets, width, bottom);
                    else renderCatalog(widgets, bottom);
                }
            }
            replacement = (WidgetModel[]) widgets.toArray(new WidgetModel[widgets.size()]);
        } catch (RuntimeException error) {
            disposePage((WidgetModel[]) widgets.toArray(new WidgetModel[widgets.size()]));
            if (!partsFailed(error)) throw error;
            renderPage();
            return;
        } catch (LinkageError error) {
            disposePage((WidgetModel[]) widgets.toArray(new WidgetModel[widgets.size()]));
            if (!partsFailed(error)) throw error;
            renderPage();
            return;
        }
        WidgetModel[] previous = pageChildren;
        try {
            root.setChildren(replacement);
        } finally {
            if (root.getChildren() == replacement) {
                pageChildren = replacement;
                disposePage(previous);
            } else {
                disposePage(replacement);
            }
        }
        root.repaint();
        MenuDiagnostics.log("PAGE_OPEN", page.id);
        if (egg != null) eggShow = MenuBridge.egg(egg);
    }

    /* ---- the hidden page: five taps on the version ---- */

    private static final String EGG = "egg";
    private static final int EGG_WIDTH = 400;
    private static final int EGG_HEIGHT = 272;

    private void tapVersion() {
        long now = System.currentTimeMillis();
        versionTaps = now >= versionTap && now - versionTap < 3000 ? versionTaps + 1 : 1;
        versionTap = now;
        if (versionTaps >= 5) {
            versionTaps = 0;
            if (EggShow.there()) open(new Page(EGG, "page.status", null));
        }
    }

    private void endEgg() {
        if (eggShow != null) eggShow.stop();
        eggShow = null;
    }

    private EggPicture renderEgg(ArrayList widgets, int width, int height) {
        label(widgets, "EggBackground", " ", 0, 0, width, height, 15, Color.WHITE, Color.WHITE);
        EggPicture picture = new EggPicture((width - EGG_WIDTH) / 2, (height - EGG_HEIGHT) / 2);
        widgets.add(picture);
        picture.init(root);
        picture.activate();
        Button all = pushButton("EggClose", 0, 0, width, height);
        all.setChildren(new WidgetModel[] {
                rowText("Nothing", " ", 0, 0, width, height, 1, TRANSPARENT, TRANSPARENT, false)});
        widgets.add(all);
        all.init(root);
        attachButton(all, true, new Runnable() { public void run() { back(); } });
        return picture;
    }

    /** One picture after the other, drawn by our own UI class from the memory of this page: nothing is loaded by the radio (its loader for picture files did not finish in the car).
     *  Only pictures with four bytes per dot are shown; any other kind is refused by the radio without an error to us. That is why the log says what the radio holds after the first one. */
    private final class EggPicture extends DynamicImage implements EggShow.Screen {
        private static final int RGBA8888 = 4356;
        private static final long PICTURE_ID = 0x6D73743265676700L;   // the radio keeps textures by this number
        private volatile BufferImage[] images;
        private volatile int asked = -1;
        private volatile int drawn = -1;
        private int wanted = -1;
        private int paints;
        private long opened = System.currentTimeMillis();
        private long first = -1;
        private String problem;
        private String held = "nothing";

        EggPicture(int x, int y) {
            init(true, 255, true, TRANSPARENT, 0, null, TRANSPARENT, -1, new Insets(),
                    Color.WHITE, Color.WHITE, false, Color.WHITE, Color.WHITE,
                    new EasingParams[0], true, EGG_HEIGHT, null, null, null, null,
                    true, "EggPicture", false, 0, null, 0, false, 0, false, new Insets(),
                    0, 0, false, true, EGG_WIDTH, x, y, 0);
            setUI(new EggUI(this));
        }

        private boolean onPage() {
            WidgetModel[] page = pageChildren;
            for (int i = 0; page != null && i < page.length; i++) if (page[i] == this) return true;
            return false;
        }

        public void pictures(ByteBuffer[] pictures, int width, int height) {
            BufferImage[] made = new BufferImage[pictures.length];
            for (int i = 0; i < made.length; i++) {
                made[i] = new BufferImage(PICTURE_ID + i, pictures[i], RGBA8888, width, height, true);
            }
            images = made;
        }

        public void show(final int picture) {
            asked = picture;
            host.enqueue(new Runnable() {
                public void run() {
                    if (!onPage()) return;
                    wanted = picture;
                    repaint();
                }
            });
        }

        public boolean ready() {
            return asked == drawn;
        }

        public void over() {
            host.enqueue(new Runnable() { public void run() { if (onPage()) back(); } });
        }

        public String report() {
            return paints + " times painted, the first after " + first + " ms, the radio holds " + held + (problem == null ? "" : ", " + problem);
        }

        void paint(Graphics3D graphics, EggUI ui, float alpha) {
            BufferImage[] all = images;
            int picture = wanted;
            if (all == null || picture < 0 || picture >= all.length || problem != null) return;
            try {
                ui.draw(graphics, all[picture], alpha);
                drawn = picture;
                if (paints++ == 0) {
                    first = System.currentTimeMillis() - opened;
                    held = ui.held();
                }
            } catch (RuntimeException error) {
                problem = error.toString();
            } catch (LinkageError error) {
                problem = error.toString();
            }
        }
    }

    /** Draws one picture over the whole widget; the origin is the corner of the widget, like in StaticImageUI. */
    private static final class EggUI extends AbstractWidgetUI {
        private final EggPicture picture;
        private ImageDrawable drawable;

        EggUI(EggPicture picture) {
            this.picture = picture;
        }

        public void paint(Graphics3D graphics, ViewModel view, WidgetModel widget, Rectangle first, Rectangle second, float alpha) {
            picture.paint(graphics, this, alpha);
        }

        void draw(Graphics3D graphics, BufferImage image, float alpha) {
            if (drawable == null) drawable = graphics.getDrawableManager().createImageDrawable();
            drawable.setImage(image);
            drawable.setSourceX(0);
            drawable.setSourceY(0);
            drawable.setSourceWidth(image.getWidth());
            drawable.setSourceHeight(image.getHeight());
            drawable.setDestinationX(0);
            drawable.setDestinationY(0);
            drawable.setDestinationWidth(EGG_WIDTH);
            drawable.setDestinationHeight(EGG_HEIGHT);
            drawable.setAlpha(alpha);
            drawable.draw();
        }

        /** The drawable in its own words: "subTextures=[" and something behind it means that the picture is in the memory of the graphics chip. */
        String held() {
            String text = String.valueOf(drawable);
            int at = text.indexOf("geometryValid");
            if (at > 0) text = text.substring(at);
            return text.length() > 240 ? text.substring(0, 240) : text;
        }

        public void deInit() {
            ImageDrawable old = drawable;
            drawable = null;
            if (old != null) old.dispose();
            super.deInit();
        }
    }

    /* ---- the look: the parts and the measures of the settings of the radio (StockSettingsStyle.part), plain areas when the skin is another one ---- */

    private boolean parts() {
        if (partsKnown == 0) {
            partsKnown = 1;
            try {
                if (settingsStyle != null && settingsStyle.hasParts()) partsKnown = 2;
            } catch (RuntimeException missing) {
                MenuDiagnostics.failure("PARTS_MISSING", missing);
            }
            MenuDiagnostics.log("PARTS", partsKnown == 2 ? "radio" : "own");
        }
        return partsKnown == 2;
    }

    /** true: the page was being made out of the pictures of the radio; from now on it is made without them. */
    private boolean partsFailed(Throwable error) {
        if (partsKnown != 2) return false;
        partsKnown = 1;
        MenuDiagnostics.failure("PARTS_FAILED", error);
        return true;
    }

    private static FontAttribs pageFont(int size) {
        return new FontAttribs("VWThesis_MIB_Regular.ttf", size, FONT_STYLE);
    }

    private TextArea line(String name, String content, int x, int y, int width, int height, int size, Color color) {
        TextArea line = rowText(name, content, x, y, width, height, size, color, TRANSPARENT, false);
        if (parts()) line.set_font(pageFont(size));
        return line;
    }

    private Color ink() {
        return parts() ? StockSettingsStyle.INK : Color.WHITE;
    }

    private WidgetModel plate(int width) {
        return parts() ? (WidgetModel) settingsStyle.part("Background", StockSettingsStyle.PLATE, 0, 0, width, ROW_HEIGHT, null)
                : rowText("Background", " ", 2, StockSettingsStyle.ROW_PANEL_TOP, width - 4, StockSettingsStyle.ROW_PANEL_HEIGHT, 1, PLATE, PLATE, false);
    }

    private WidgetModel sign(int sign, int x) {
        return parts() ? (WidgetModel) settingsStyle.part("Image", sign, x, 16, 39, 39, StockSettingsStyle.INK)
                : rowText("Image", sign == StockSettingsStyle.TICK ? "X" : sign == StockSettingsStyle.BOX ? "-" : ">", x, 16, 39, 39, 26, Color.WHITE, TRANSPARENT, true);
    }

    private static WidgetModel[] array(ArrayList widgets) {
        return (WidgetModel[]) widgets.toArray(new WidgetModel[widgets.size()]);
    }

    private void words(ArrayList widgets, String name, String content, int x, int y, int width, int height, int size, Color color) {
        TextArea text = line(name, content, x, y, width, height, size, color);
        text.set_lineBreakMode(TextAreaModel.LINEBREAKMODE_WORD);
        widgets.add(text);
        text.init(root);
        text.activate();
    }

    private void partButton(ArrayList widgets, String name, WidgetModel[] parts, int x, int y, int width, int height, Runnable selection) {
        Button button = pushButton(name, x, y, width, height);
        button.setChildren(parts);
        widgets.add(button);
        button.init(root);
        attachButton(button, true, selection);
    }

    /** Black, the title at the top left, the keys at the top right, below them the coloured line. */
    private void frame(ArrayList widgets, String title, boolean help, int width, int height) {
        boolean stock = parts();
        label(widgets, "ModMenuBackground", " ", 0, 0, width, height, 15, Color.BLACK, Color.BLACK);
        words(widgets, "ModMenuTitle", title, TEXT_X, 8, help ? TITLE_WIDTH - KEY_SIZE - 4 : TITLE_WIDTH, 44, stock ? 35 : 28, Color.WHITE);
        if (stock) {
            StaticImage rule = settingsStyle.line(width);
            widgets.add(rule);
            rule.init(root);
            rule.activate();
        }
        int x = width - KEY_SIZE - 20;
        ArrayList back = new ArrayList();
        if (stock) {
            back.add(settingsStyle.part("Background", StockSettingsStyle.KEY, 0, 0, KEY_SIZE, KEY_SIZE, null));
            back.add(settingsStyle.part("Image", StockSettingsStyle.RETURN, 11, 11, 39, 39, null));
        } else {
            for (int i = 0; i < ARROW.length; i++) back.add(rowText("BackStroke", " ", ARROW[i][0] + 6, ARROW[i][1] + 9, ARROW[i][2], ARROW[i][3], 1, HEADER, HEADER, false));
        }
        partButton(widgets, "Back", array(back), x, 1, KEY_SIZE, KEY_SIZE, new Runnable() { public void run() { back(); } });
        if (!help) return;
        ArrayList question = new ArrayList();
        if (stock) question.add(settingsStyle.part("Background", StockSettingsStyle.KEY, 0, 0, KEY_SIZE, KEY_SIZE, null));
        TextArea mark = line("Caption", "?", 0, 8, KEY_SIZE, 44, 35, Color.WHITE);
        mark.set_alignmentHorizontal(AbstractTextModel.ALIGNMENTHORIZONTAL_CENTER);
        question.add(mark);
        partButton(widgets, "Help", array(question), x - KEY_SIZE - 4, 1, KEY_SIZE, KEY_SIZE, new Runnable() {
            public void run() { open(new Page("help", "ui.instructions", null)); }
        });
    }

    private static final int[][] ARROW = {
        {13, 11, 18, 3}, {14, 9, 4, 3}, {17, 6, 4, 3}, {14, 13, 4, 3}, {17, 16, 4, 3},
        {30, 12, 4, 3}, {33, 14, 3, 4}, {35, 17, 3, 7}, {33, 24, 3, 4},
        {30, 26, 4, 3}, {16, 28, 15, 3}
    };

    /** A key as wide as wanted, its writing in the middle. */
    private void plateKey(ArrayList widgets, String name, String title, int x, int y, int width, Runnable selection) {
        TextArea caption = line("TextLabel", title, 8, 13, width - 16, 44, 30, ink());
        caption.set_alignmentHorizontal(AbstractTextModel.ALIGNMENTHORIZONTAL_CENTER);
        partButton(widgets, name, new WidgetModel[] {plate(width), caption}, x, y, width, ROW_HEIGHT, selection);
    }

    /** One row of a list as the settings of the radio have it: dark writing on a grey plate, a box to tick on the left or an arrow at the end, the value before it. */
    private PageRow itemRow(String name, final String title, final String value, final int sign, Runnable selection) {
        return new PageRow(name, new Look() {
            public WidgetModel[] parts() {
                boolean box = sign == StockSettingsStyle.TICK || sign == StockSettingsStyle.BOX;
                int from = box ? 71 : TEXT_X;
                int to = sign == StockSettingsStyle.CHEVRON ? 672 : ROW_WIDTH - TEXT_X;
                int room = value.length() == 0 ? 0 : VALUE_WIDTH;
                ArrayList parts = new ArrayList();
                parts.add(plate(ROW_WIDTH));
                parts.add(sign(sign, box ? 16 : 680));
                parts.add(line("TextLabel", title, from, 13, to - room - from, 44, 30, ink()));
                if (room != 0) {
                    TextArea text = line("Value", value, to - room, 13, room, 44, 30, ink());
                    text.set_alignmentHorizontal(AbstractTextModel.ALIGNMENTHORIZONTAL_RIGHT);
                    parts.add(text);
                }
                return array(parts);
            }
        }, ROW_HEIGHT, selection);
    }

    /** Something to read: what it is in small writing, below it the value. */
    private PageRow valueRow(String name, final String title, final String value, Runnable selection) {
        return new PageRow(name, new Look() {
            public WidgetModel[] parts() {
                return new WidgetModel[] {plate(ROW_WIDTH),
                        line("Caption", title, TEXT_X, 8, ROW_WIDTH - 2 * TEXT_X, 24, 19, ink()),
                        line("Value", value, TEXT_X, 30, ROW_WIDTH - 2 * TEXT_X, 34, 26, ink())};
            }
        }, ROW_HEIGHT, selection);
    }

    /** White writing on black; an empty title leaves only the text. */
    private PageRow textRow(String name, final String title, final String content, final int height, final int size) {
        return new PageRow(name, new Look() {
            public WidgetModel[] parts() {
                int top = title.length() == 0 ? 0 : 38;
                TextArea text = line("Text", content, TEXT_X, top, ROW_WIDTH - 2 * TEXT_X, height - top - 6, size, SOFT);
                text.set_lineBreakMode(TextAreaModel.LINEBREAKMODE_WORD);
                text.set_alignmentVertical(TextAreaModel.ALIGNMENTVERTICAL_TOP);
                if (top == 0) return new WidgetModel[] {text};
                return new WidgetModel[] {line("TextLabel", title, TEXT_X, 2, ROW_WIDTH - 2 * TEXT_X, 36, 28, Color.WHITE), text};
            }
        }, height, null);
    }

    /** Returns where the space above it ends. */
    private int renderError(ArrayList widgets, int width, int bottom) {
        String error = settings.error();
        if (error == null) return bottom;
        String message = text(error);
        words(widgets, "SettingsError", error.equals(message) ? text("ui.apply_failed") : message, TEXT_X, bottom - 38, width - 2 * TEXT_X, 34, 22, WARNING);
        return bottom - 40;
    }

    private void renderCatalog(ArrayList widgets, int bottom) {
        ArrayList rows = new ArrayList();
        for (int i = 0; i < MenuCatalog.ITEMS.length; i++) {
            final String[] item = MenuCatalog.ITEMS[i];
            if (!page.id.equals(item[0])) continue;
            boolean toggle = "toggle".equals(item[2]);
            rows.add(itemRow(item[3], text(item[1]), "choice".equals(item[2]) ? displayValue(item) : "",
                    !toggle ? StockSettingsStyle.CHEVRON : "true".equals(settings.get(item[3])) ? StockSettingsStyle.TICK : StockSettingsStyle.BOX,
                    new Runnable() { public void run() { selectItem(item); } }));
        }
        scrollList(widgets, rows, bottom);
    }

    private void selectItem(String[] item) {
        String type = item[2];
        if ("toggle".equals(type)) {
            change(item[3], "true".equals(settings.get(item[3])) ? "false" : "true");
        } else if ("page".equals(type)) {
            open(new Page(item[3], MenuCatalog.title(item[3]), null));
        } else if ("choice".equals(type)) {
            open(new Page(item[3], item[1], item));
        }
    }

    private void open(Page next) {
        history.add(page);
        page = next;
        renderPage();
    }

    private void change(String key, String value) {
        if (settings.canEdit(key)) {
            settings.set(key, value);
            renderPage();
        }
    }

    private void apply() {
        boolean saved = settings.requestApply();
        if (settings.takeReconnect()) mst2.eu.cluster.MenuBridge.reconnect();
        observedApplyState = settings.applyState();
        if (saved && "confirm".equals(page.id)) {      // asked on the way out: saved, so out
            closeMenu("saved");
            return;
        }
        renderPage();
    }

    private void renderConfirm(ArrayList widgets, int width, int height) {
        words(widgets, "ExitHint", text("ui.exit_hint"), TEXT_X, 78, width - 2 * TEXT_X, 76, 24, SOFT);
        int y = 166;
        plateKey(widgets, "SaveAndClose", text("ui.save"), 0, y, width, new Runnable() { public void run() { apply(); } });
        plateKey(widgets, "DiscardAndClose", text("ui.discard_exit"), 0, y + ROW_STEP, width, new Runnable() {
            public void run() {
                settings.discard();
                closeMenu("discarded");
            }
        });
        plateKey(widgets, "KeepEditing", text("ui.edit_again"), 0, y + 2 * ROW_STEP, width, new Runnable() { public void run() { back(); } });
        renderError(widgets, width, height);
    }

    private void back() {
        if (saving()) return;
        if (history.isEmpty()) {
            requestExit("back");
        } else {
            page = (Page) history.remove(history.size() - 1);
            renderPage();
        }
    }

    private void requestExit(String reason) {
        if (saving() || "confirm".equals(page.id)) return;
        if (settings.isDirty()) {
            open(new Page("confirm", "ui.unsaved", null));
        } else {
            closeMenu(reason);
        }
    }

    private void renderChoices(ArrayList widgets, int width, int bottom) {
        final String id = page.item[3];
        String[] choices = MenuSettings.choices(id);
        String current = settings.get(id);
        ArrayList rows = new ArrayList();
        for (int i = 0; i < choices.length; i++) {
            final String choice = choices[i];
            rows.add(itemRow(key("Choice.", choice), text(key("choice.", choice)), "", choice.equals(current) ? StockSettingsStyle.TICK : StockSettingsStyle.BOX,
                    new Runnable() { public void run() { change(id, choice); } }));
        }
        int end = Math.min(bottom, LIST_Y + choices.length * ROW_STEP - StockSettingsStyle.ROW_SPACING);
        scrollList(widgets, rows, end);
        if (bottom - end >= 60 && page.item[6].length() != 0) {
            words(widgets, "ChoiceHint", text(page.item[6]), TEXT_X, end + 4, width - 2 * TEXT_X, Math.min(90, bottom - end - 6), 22, SOFT);
        }
    }

    private static String key(String prefix, String suffix) {
        return new StringBuffer(prefix).append(suffix).toString();
    }

    private void renderStatus(ArrayList widgets, int width, int height) {
        Hashtable service = MenuService.read(page.id);
        ArrayList rows = new ArrayList();
        for (int i = 0; i < MenuCatalog.ITEMS.length; i++) {
            String[] item = MenuCatalog.ITEMS[i];
            if (!page.id.equals(item[0])) continue;
            boolean version = "identity.installed".equals(item[3]) || "identity.hmi".equals(item[3]);
            rows.add(valueRow(item[3], text(item[1]), serviceValue(service, item[3]), version
                    ? new Runnable() { public void run() { tapVersion(); } } : null));
        }
        rows.add(textRow("ProjectCredit", "", text("ui.project_credit"), ROW_HEIGHT, 19));
        int bottom = height - ROW_HEIGHT;
        final String logs = MenuBridge.logState();
        plateKey(widgets, "RefreshService", text("service.refresh"), 0, bottom, width / 2, new Runnable() { public void run() { renderPage(); } });
        plateKey(widgets, "SaveLogs", text("service.logs"), width / 2, bottom, width / 2, new Runnable() {
            public void run() { if (!"saving".equals(logs)) saveLogs(); }
        });
        if (logs.length() != 0) {
            String result = text(key("logs.", logs));
            if ("saved".equals(logs)) {
                result = new StringBuffer(result).append(" ").append(MenuBridge.logEntry()).toString();
            }
            bottom -= 40;
            words(widgets, "LogsResult", result, TEXT_X, bottom + 2, width - 2 * TEXT_X, 34, 22, WARNING);
        }
        scrollList(widgets, rows, bottom);
    }

    private void saveLogs() {
        final Page shown = page;
        MenuBridge.saveLogs(new Runnable() {
            public void run() {
                host.enqueue(new Runnable() {
                    public void run() {
                        if (host.active == NativeModMenu.this && !detaching && pageChildren != null && page == shown) renderPage();
                    }
                });
            }
        });
        renderPage();
    }

    private String serviceValue(Hashtable service, String id) {
        String actual = (String)service.get(id);
        if (actual == null) return text("ui.no_data");
        String translationKey = key(id + ".", actual.toLowerCase(Locale.ENGLISH));
        String translated = text(translationKey);
        return translationKey.equals(translated) ? actual : translated;
    }

    /** What every row of the page before is for. */
    private void renderHelp(ArrayList widgets, int height) {
        Page source = (Page) history.get(history.size() - 1);
        ArrayList rows = new ArrayList();
        for (int i = 0; i < MenuCatalog.ITEMS.length; i++) {
            String[] item = MenuCatalog.ITEMS[i];
            if (source.id.equals(item[0]) && item[6].length() != 0) {
                rows.add(textRow(key("Help.", item[3]), text(item[1]), text(item[6]), 100, 22));
            }
        }
        scrollList(widgets, rows, height);
    }

    private void scrollList(ArrayList widgets, ArrayList rows, int bottom) {
        int height = bottom - LIST_Y;
        PageList items = new PageList(page, height, rows);
        widgets.add(items);
        items.init(root);
        items.activate();
        items.validateListImmediately(ListValidationControl.INVALID_LIST_LUT
                | ListValidationControl.INVALID_LIST_VIEWPORT
                | ListValidationControl.INVALID_LIST_NO_ANIMATIONS);
        items.setValue(Math.max(items.getMinimum(), Math.min(page.scrollPosition, items.getMaximum())));

        Scrollbar bar = StockSettingsStyle.scrollbar(settingsStyle, items,
                root.get_width() - StockSettingsStyle.SCROLLBAR_WIDTH - 6, LIST_Y, height);
        widgets.add(bar);
        bar.init(root);
        bar.activate();
    }

    private final class PageList extends WidgetList {
        final Page owner;

        PageList(Page owner, int height, ArrayList rows) {
            this.owner = owner;
            geometry(this, "ModMenuRows", 0, LIST_Y, ROW_WIDTH, height);
            if (settingsStyle != null && settingsStyle.listEasing != null) {
                set_easing(settingsStyle.listEasing);
            }
            set_interactive(true);
            set_orientation(WidgetListModel.ORIENTATION_VERTICAL_WRAP);
            set_spacingVertical(StockSettingsStyle.ROW_SPACING);
            set_browsingHideScrollBar(true);
            set_scrollTypeTouch(TemplateListModel.SCROLLTYPETOUCH_ITEMWISE);
            set_scrollTypeRotary(TemplateListModel.SCROLLTYPEROTARY_LAST_ELEMENT);
            set_forwardPressDelay(120);
            setUI(new WidgetListUI());
            setController(new DefaultWidgetListController());
            setChildren((WidgetModel[]) rows.toArray(new WidgetModel[rows.size()]));
            setWidgetCloneFactory(new WidgetCloneFactory() {
                public WidgetCloneable createWidgetCloneable(WidgetCloneable master) {
                    return new PageRow((PageRow) master);
                }

                public void destroyWidgetCloneable(WidgetCloneable clone) {
                    ((PageRow) clone).setParent(null);
                }
            });
        }
    }

    /** What a row looks like; asked again for every clone the list makes. */
    private interface Look {
        WidgetModel[] parts();
    }

    private final class PageRow extends ListItem {
        private final Look look;
        private final Runnable selection;
        private final Button button;
        private OutEventAdapter listener;

        PageRow(PageRow master) {
            this(master.get_name(), master.look, master.get_height(), master.selection);
        }

        PageRow(String name, Look look, int height, Runnable selection) {
            this.look = look;
            this.selection = selection;
            geometry(this, name, 0, 0, ROW_WIDTH, height);
            set_scalingX(1.0f);
            set_scalingY(1.0f);
            set_scalingZ(1.0f);
            set_selectable(selection != null);
            setUI(new ListItemUI());
            setController(new DefaultListItemController());
            if (selection == null) {
                button = null;
                setChildren(look.parts());
                return;
            }
            button = pushButton(name, 0, 0, ROW_WIDTH, height);
            button.setChildren(look.parts());
            set_selectedButtonRefs(new AbstractButtonModel[] {button});
            setChildren(new WidgetModel[] {button});
        }

        public void init(ViewModel view) {
            super.init(view);
            if (button == null) return;
            button.set_enabled(true);
            listener = addSelectionListener(button, selection);
        }

        public void deInit() {
            if (listener != null) {
                ((DefaultPushButtonController) button.getController()).removeOutEventListener(listener);
                listener = null;
            }
            super.deInit();
        }
    }

    private TextArea label(ArrayList widgets, String name, String content, int x, int y,
            int width, int height, int size, Color foreground, Color background) {
        TextArea label = rowText(name, content, x, y, width, height, size, foreground, background, false);
        widgets.add(label);
        label.init(root);
        label.activate();
        return label;
    }

    private static TextArea rowText(String name, String content, int x, int y, int width, int height,
            int size, Color foreground, Color background, boolean centered) {
        TextArea label = textArea(x, y, width, height, size, background, centered);
        label.set_name(name);
        label.set_colorForeground(foreground);
        label.set_text(content);
        return label;
    }

    private void attachButton(final Button button, boolean enabled, final Runnable selection) {
        button.set_enabled(enabled);
        button.activate();
        addSelectionListener(button, selection);
    }

    private OutEventAdapter addSelectionListener(final Button button, final Runnable selection) {
        OutEventAdapter listener = new OutEventAdapter() {
            public void outHMIEventFired(String event) {
                if ("released".equals(event) && button.is_enabled() && belongsToPage(button)) {
                    final WidgetModel[] source = pageChildren;
                    host.enqueue(new Runnable() {
                        public void run() {
                            if (host.active == NativeModMenu.this && !detaching && closeReason == null
                                    && pageChildren != null && pageChildren == source
                                    && belongsToPage(button) && menuView(desktop) == root) {
                                selection.run();
                            }
                        }
                    });
                }
            }
        };
        ((DefaultPushButtonController) button.getController()).addOutEventListener(listener);
        return listener;
    }

    private boolean belongsToPage(WidgetModel widget) {
        for (WidgetModel parent = widget.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == root) return true;
        }
        return false;
    }

    private boolean closeMenu(String reason) {
        endEgg();
        host.visiblePage = null;
        openToken = null;
        closeReason = reason;
        WidgetModel[] previous = pageChildren;
        WidgetModel[] current = root.getChildren();
        if (previous != null && (current == previous || (pageRestorePending && current == menuChildren))) {
            try {
                // Container publishes the new array before notifying its children.
                // Reapply both trees if a failed notification left the stock array
                // installed without its parent and listener bookkeeping.
                if (current == menuChildren) {
                    root.setChildren(previous);
                }
                root.setChildren(menuChildren);
            } catch (RuntimeException error) {
                pageRestorePending = true;
                MenuDiagnostics.failure("PAGE_RESTORE_FAILED", error);
                return false;
            } catch (LinkageError error) {
                pageRestorePending = true;
                MenuDiagnostics.failure("PAGE_RESTORE_FAILED", error);
                return false;
            }
            repaintRoot();
        }
        if (settings != null && (settings.locked()
                || (("view-left".equals(reason) || "view-covered".equals(reason)) && settings.isDirty()))) {
            host.interruptedSettings = settings;
        }
        settings = null;
        pageRestorePending = false;
        pageChildren = null;
        menuChildren = null;
        snapshot = null;
        closeReason = null;
        page = null;
        history.clear();
        disposePage(previous);
        if (previous != null) {
            MenuDiagnostics.log("PAGE_CLOSE", reason);
        }
        return true;
    }

    private void repaintRoot() {
        try {
            root.repaint();
        } catch (RuntimeException error) {
            MenuDiagnostics.failure("REPAINT_FAILED", error);
        } catch (LinkageError error) {
            MenuDiagnostics.failure("REPAINT_FAILED", error);
        }
    }

    private static void disposePage(WidgetModel[] widgets) {
        if (widgets == null) {
            return;
        }
        // Release the scrollbar's adjustment subscription before retiring its list.
        for (int i = widgets.length - 1; i >= 0; i--) {
            try {
                widgets[i].deActivate();
                widgets[i].stopInternalAnimations();
                widgets[i].deInit();
                ((AbstractWidget) widgets[i]).setParent(null);
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("WIDGET_DISPOSE_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("WIDGET_DISPOSE_FAILED", error);
            }
        }
    }

    private void detach() {
        detaching = true;
        boolean pageRestored = closeMenu("view-left");
        removeViewListener();
        if (!releaseAbove()) {
            return;
        }
        if (!restoreList()) {
            return;
        }
        // A stock clone factory cannot service a mod master. Restore the factory
        // only after the widget list and its lookup table contain stock items.
        if (!restoreFactory()) {
            return;
        }
        for (int i = 0; i < clones.size(); i++) {
            disposeItem((ModItem) clones.get(i));
        }
        clones.clear();
        try {
            entry.getItemClones().clear();
            entry.setHelperItemClone(null);
            entry.setDragItemClone(null);
        } catch (RuntimeException error) {
            MenuDiagnostics.failure("ENTRY_CLONE_CLEANUP_FAILED", error);
        } catch (LinkageError error) {
            MenuDiagnostics.failure("ENTRY_CLONE_CLEANUP_FAILED", error);
        }
        if (!entryDisposed) {
            entryDisposed = true;
            disposeItem(entry);
        }
        if (pageRestored && !listenerAttached && host.active == this) {
            host.active = null;
        }
        repaintRoot();
    }

    /** Several mods may each put an entry into this list, everyone lies on the ones before. run() = the one below has to go: this one goes first. */
    private interface Factory extends WidgetCloneFactory, Runnable {}

    /** An entry of another mod (AirPlay) lies on this one when it came later: it goes first. false: it is still there, the next round tries again. */
    private boolean releaseAbove() {
        for (int i = 0; i < 4; i++) {
            WidgetCloneFactory top = list.getWidgetCloneFactory();
            if (top == cloneFactory || !(top instanceof Runnable)) return true;
            try {
                ((Runnable) top).run();
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("PARTNER_DETACH_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("PARTNER_DETACH_FAILED", error);
            }
            if (list.getWidgetCloneFactory() == top) return ++releaseTries > 10;
        }
        return true;
    }

    private void removeViewListener() {
        if (listenerAttached) {
            try {
                root.removeViewChangedListener(this);
                listenerAttached = false;
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("VIEW_LISTENER_REMOVE_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("VIEW_LISTENER_REMOVE_FAILED", error);
            }
        }
    }

    private boolean restoreList() {
        WidgetModel[] current = list.getChildren();
        if (current != nativeItems && (current != stockItems || !listRestorePending)) {
            return true;
        }
        listRestorePending = true;
        try {
            if (current == stockItems) {
                list.setChildren(nativeItems);
            }
            replaceListChildren(stockItems);
            listRestorePending = false;
        } catch (Exception error) {
            MenuDiagnostics.failure("ENTRY_RESTORE_FAILED", error);
        } catch (LinkageError error) {
            MenuDiagnostics.failure("ENTRY_RESTORE_FAILED", error);
        }
        return !listRestorePending;
    }

    private boolean restoreFactory() {
        try {
            if (list.getWidgetCloneFactory() == cloneFactory) {
                list.setWidgetCloneFactory(stockFactory);
            }
            return true;
        } catch (RuntimeException error) {
            MenuDiagnostics.failure("CLONE_FACTORY_RESTORE_FAILED", error);
        } catch (LinkageError error) {
            MenuDiagnostics.failure("CLONE_FACTORY_RESTORE_FAILED", error);
        }
        return false;
    }

    private static void disposeItem(ModItem item) {
        try {
            item.setListItemChangedListener(null);
            item.deActivate();
            item.stopInternalAnimations();
            item.deInit();
            item.setParent(null);
        } catch (RuntimeException error) {
            MenuDiagnostics.failure("ENTRY_DISPOSE_FAILED", error);
        } catch (LinkageError error) {
            MenuDiagnostics.failure("ENTRY_DISPOSE_FAILED", error);
        }
    }

    public void viewLeft(View view) {
        if (host.active == this && view == root) {
            try {
                detach();
            } catch (RuntimeException error) {
                MenuDiagnostics.failure("ENTRY_DETACH_FAILED", error);
            } catch (LinkageError error) {
                MenuDiagnostics.failure("ENTRY_DETACH_FAILED", error);
            }
        }
    }

    public void viewCovered() {
        // The OEM popup keeps ownership of the screen and input.
        host.enqueue(new Runnable() {
            public void run() {
                if (host.active == NativeModMenu.this) {
                    closeMenu("view-covered");
                }
            }
        });
    }

    public void viewUncovered() {}
    public void viewEntered(View view) {}
    public void viewInited(View view) {}

    private static Button pushButton(String name, int x, int y, int width, int height) {
        Button button = new Button();
        geometry(button, name, x, y, width, height);
        button.set_buttonMode(ButtonModel.BUTTONMODE_DEFAULT);
        button.set_interactive(true);
        button.setUI(new ButtonUI());
        button.setController(new DefaultPushButtonController());
        return button;
    }

    private static TextArea textArea(int x, int y, int width, int height,
            int size, Color background, boolean centered) {
        TextArea label = new TextArea();
        geometry(label, "ModMenuText", x, y, width, height);
        label.setUI(new TextAreaUI());
        label.set_colorBackground(background);
        label.set_colorForeground(Color.WHITE);
        label.set_padding(new Insets());
        label.set_font(new FontAttribs("VWTextCarUI-Regular.ttf", size, FONT_STYLE));
        label.set_alignmentHorizontal(centered ? AbstractTextModel.ALIGNMENTHORIZONTAL_CENTER
                : AbstractTextModel.ALIGNMENTHORIZONTAL_LEFT);
        label.set_alignmentVertical(TextAreaModel.ALIGNMENTVERTICAL_CENTER);
        label.set_lineBreakMode(TextAreaModel.LINEBREAKMODE_NONE);
        return label;
    }

    private static void geometry(AbstractWidget widget, String name,
            int x, int y, int width, int height) {
        widget.init(true, 255, true, new EasingParams[0], true, height, false,
                name, 0, new Insets(), true, width, x, y);
    }

}
