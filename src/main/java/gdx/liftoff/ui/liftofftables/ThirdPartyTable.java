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

package gdx.liftoff.ui.liftofftables;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import gdx.liftoff.ui.panels.ThirdPartyPanel;

import static gdx.liftoff.Main.*;

/**
 * This table displays the third party panel in the normal workflow.
 */
public class ThirdPartyTable extends LiftoffTable {
    private ThirdPartyPanel thirdPartyPanel;

    public ThirdPartyTable() {
        populate();
    }

    public void populate() {
        clearChildren();
        setBackground(skin.getDrawable("black"));
        pad(SPACE_LARGE).padLeft(SPACE_HUGE).padRight(SPACE_HUGE);

        //third party panel
        defaults().space(SPACE_HUGE);
        thirdPartyPanel = new ThirdPartyPanel(false);
        add(thirdPartyPanel).grow().spaceTop(0).maxHeight(550);

        row();
        Table table = new Table();
        add(table).bottom().growX();

        //previous button
        TextButton textButton = new TextButton(prop.getProperty("previous"), skin);
        table.add(textButton).uniformX().fillX();
        addHandListener(textButton);
        addTooltip(textButton, Align.top, prop.getProperty("previousTip"));
        onChange(textButton, () -> root.previousTable());

        //empty space between the buttons
        table.add().growX().space(SPACE_SMALL);

        //next button
        textButton = new TextButton(prop.getProperty("next"), skin);
        table.add(textButton).uniformX().fillX();
        addHandListener(textButton);
        addTooltip(textButton, Align.top, prop.getProperty("nextTip"));
        onChange(textButton, () -> root.nextTable());
    }

    @Override
    public void captureKeyboardFocus() {
        thirdPartyPanel.captureKeyboardFocus();
    }

    @Override
    public void finishAnimation() {

    }
}
