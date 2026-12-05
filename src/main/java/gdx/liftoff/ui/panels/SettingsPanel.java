package gdx.liftoff.ui.panels;

import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.ray3k.stripe.PopTable;
import com.ray3k.stripe.PopTable.TableShowHideListener;
import gdx.liftoff.ui.UserData;
import gdx.liftoff.ui.dialogs.FullscreenDialog;
import gdx.liftoff.ui.dialogs.GradleDialog;

import static gdx.liftoff.Main.*;

/**
 * A table to display the project settings
 */
public class SettingsPanel extends Table implements Panel {
    /** The first libGDX version that ships a gdx-bom; older versions cannot be used with the BOM-based build files. */
    private static final String FIRST_BOM_GDX_VERSION = "1.14.2";

    private TextField keyboardFocus;

    public SettingsPanel(boolean fullscreen) {
        populate(fullscreen);
    }

    public void populate(boolean fullscreen) {
        //title
        Label label = new Label(prop.getProperty("advanced"), skin, "header");
        add(label).space(SPACE_HUGE);

        row();
        Table table = new Table();
        add(table).growX();

        //libgdx version
        table.columnDefaults(0).right().expandX();
        table.columnDefaults(1).expandX().left().prefWidth(100).minWidth(50);
        table.defaults().spaceTop(SPACE_SMALL).spaceLeft(SPACE_MEDIUM);
        TextField libgdxTextField = addField(prop.getProperty("gdxVersion"),
            String.format(prop.getProperty("gdxVersionTip"), prop.getProperty("libgdxDefaultVersion")),
            UserData.libgdxVersion, table, true);
        onChange(libgdxTextField, () -> {
            String version = libgdxTextField.getText();
            if (isOlderThanFirstBomVersion(version)) {
                // gdx-bom was introduced with 1.14.2; older libGDX versions have no BOM to resolve against.
                libgdxTextField.setText(prop.getProperty("libgdxDefaultVersion"));
                UserData.libgdxVersion = prop.getProperty("libgdxDefaultVersion");
            } else {
                UserData.libgdxVersion = version;
            }
        });

        //java version
        TextField javaTextField = addField(prop.getProperty("javaVersion"),
            prop.getProperty("javaVersionTip"), UserData.javaVersion, table);
        onChange(javaTextField, () -> {
            UserData.javaVersion = javaTextField.getText();
            if (FullscreenDialog.fullscreenDialog != null) {
                FullscreenDialog.fullscreenDialog.updatePathsError();
                FullscreenDialog.fullscreenDialog.updateGenerateButtons();
            }
            if (root.settingsTable != null) {
                root.settingsTable.updateError();
                root.settingsTable.updateGenerateButton();
            }
        });

        //application version
        TextField applicationTextField = addField(prop.getProperty("version"),
            prop.getProperty("versionTip"), UserData.appVersion, table);
        onChange(applicationTextField, () -> UserData.appVersion = applicationTextField.getText());

        //add gui assets
        table.defaults().spaceTop(SPACE_MEDIUM);
        ImageButton guiImageButton = addCheck(prop.getProperty("generateSkin"), prop.getProperty("generateSkinTip"), UserData.addGuiAssets, table);
        onChange(guiImageButton, () -> UserData.addGuiAssets = guiImageButton.isChecked());

        //add readme
        ImageButton readmeImageButton = addCheck(prop.getProperty("generateReadme"), prop.getProperty("generateReadmeTip"), UserData.addReadme, table);
        onChange(readmeImageButton, () -> UserData.addReadme = readmeImageButton.isChecked());

        //add gradle tasks
        row();
        TextButton textButton = new TextButton(prop.getProperty("gradleTasksButton"), skin);
        add(textButton).spaceTop(SPACE_HUGE);
        addHandListener(textButton);
        addTooltip(textButton, Align.top, prop.getProperty("gradleTasksTipShort"));
        onChange(textButton, () -> {
            PopTable pop = GradleDialog.show(fullscreen);
            pop.addListener(new TableShowHideListener() {
                @Override
                public void tableShown(Event event) {

                }

                @Override
                public void tableHidden(Event event) {
                    captureKeyboardFocus();
                }
            });
        });
    }

    private TextField addField(String text, String tip, String version, Table table) {
        return addField(text, tip, version, table, false);
    }

    /**
     * Convenience method to add a text field setting
     *
     * @param text             The name of the setting
     * @param tip              A short description of the setting
     * @param table            The table to add this setting to
     * @param setKeyboardFocus True indicates that this textfield should take keyboard focus when the screen is switched
     */
    private TextField addField(String text, String tip, String version, Table table, boolean setKeyboardFocus) {
        table.row();
        Label label = new Label(text, skin, "field");
        label.setTouchable(Touchable.enabled);
        label.setEllipsis("...");
        table.add(label).minWidth(0);

        TextField textField = new TextField("", skin);
        textField.setText(version);
        table.add(textField);
        addTooltip(textField, label, Align.top, TOOLTIP_WIDTH, tip);
        addIbeamListener(textField);
        addLabelHighlight(textField, label, false);
        if (setKeyboardFocus) keyboardFocus = textField;
        return textField;
    }

    /**
     * Convenience method to add a check mark setting
     *
     * @param text  The name of the setting
     * @param tip   A short description of the setting
     * @param table The table to add this setting to
     */
    private ImageButton addCheck(String text, String tip, Boolean checked, Table table) {
        table.row();
        Label label = new Label(text, skin, "field");
        label.setTouchable(Touchable.enabled);
        label.setEllipsis("...");
        table.add(label).minWidth(0);

        ImageButton imageButton = new ImageButton(skin, "check");
        imageButton.left();
        imageButton.setChecked(checked);
        table.add(imageButton);
        addTooltip(imageButton, label, Align.top, TOOLTIP_WIDTH, tip);
        addHandListener(imageButton);
        addLabelHighlight(imageButton, label);

        return imageButton;
    }

    @Override
    public void captureKeyboardFocus() {
        stage.setKeyboardFocus(keyboardFocus);
        keyboardFocus.selectAll();
    }

    /** Returns true if the given version is older than {@link #FIRST_BOM_GDX_VERSION} or cannot be parsed. */
    private static boolean isOlderThanFirstBomVersion(String version) {
        try {
            String[] parts = version.split("\\.");
            String[] minimum = FIRST_BOM_GDX_VERSION.split("\\.");
            for (int i = 0; i < Math.min(parts.length, minimum.length); i++) {
                int part = Integer.parseInt(parts[i]);
                int min = Integer.parseInt(minimum[i]);
                if (part != min) return part < min;
            }
            return false;
        } catch (NumberFormatException e) {
            return true;
        }
    }
}
