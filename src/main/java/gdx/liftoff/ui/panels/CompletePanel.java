/*
 * Copyright (c) 2026 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package gdx.liftoff.ui.panels;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import gdx.liftoff.ui.LogoWidget;
import gdx.liftoff.ui.UserData;

import static gdx.liftoff.Main.*;

/**
 * The panel that displays the result of project generation
 */
public class CompletePanel extends Table implements Panel {
    public CompletePanel(boolean fullscreen) {
        populate(fullscreen);
    }

    @Override
    public void populate(boolean fullscreen) {
        clearChildren();
        //logo
        defaults().space(SPACE_MEDIUM);
        LogoWidget logo = new LogoWidget(true);
        add(logo);

        //title
        row();
        Label label = new Label(prop.getProperty("complete"), skin, "header");
        add(label);

        //scrollable area includes the output label only
        row();
        Table scrollTable = new Table();
        scrollTable.pad(SPACE_SMALL);
        ScrollPane scrollPane = new ScrollPane(scrollTable, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setFlickScroll(false);
        scrollPane.setScrollingDisabled(true, false);
        add(scrollPane).growX().maxWidth(350).maxHeight(300);
        addScrollFocusListener(scrollPane);

        //output label
        Label outputLabel = new Label(UserData.log, skin, "descriptionWithMarkup");
        outputLabel.setWrap(true);
        outputLabel.setAlignment(Align.center, Align.center);
        scrollTable.add(outputLabel).grow();

        //scroll to the bottom
        addAction(Actions.delay(.3f, Actions.run(() -> {
            scrollPane.setScrollPercentY(1);
        })));
    }

    @Override
    public void captureKeyboardFocus() {

    }
}
