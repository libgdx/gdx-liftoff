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

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import gdx.liftoff.ui.panels.CompleteButtonsPanel;
import gdx.liftoff.ui.panels.CompletePanel;
import gdx.liftoff.ui.panels.GeneratingPanel;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.*;
import static gdx.liftoff.Main.*;

/**
 * The final table in the workflow. An animation begins by showing the generating panel first. Then it displays the
 * complete and complete buttons panels.
 */
public class CompleteTable extends LiftoffTable {
    private GeneratingPanel generatingPanel;
    private Table completeTable;
    private CompletePanel completePanel;

    public CompleteTable() {
        populate();
    }

    @Override
    public void populate() {
        clearChildren();
        setBackground(skin.getDrawable("black"));
        pad(SPACE_LARGE).padLeft(SPACE_HUGE).padRight(SPACE_HUGE);

        //generating panel
        generatingPanel = new GeneratingPanel(false);

        completeTable = new Table();
        stack(generatingPanel, completeTable);

        //complete panel
        completeTable.defaults().space(SPACE_MEDIUM);
        completePanel = new CompletePanel(false);
        completeTable.add(completePanel);

        //complete buttons panel
        completeTable.row();
        CompleteButtonsPanel completeButtonsPanel = new CompleteButtonsPanel(false);
        completeTable.add(completeButtonsPanel);

        //animation initial setup
        completeTable.setColor(CLEAR_WHITE);
        completeTable.setTouchable(Touchable.disabled);

        //animation
        addAction(sequence(
            delay(1f),
            new Action() {
                @Override
                public boolean act(float v) {
                    if (generatingProject) return false;
                    else {
                        completePanel.populate(false);
                        return true;
                    }
                }
            },
            targeting(generatingPanel, fadeOut(.3f)),
            targeting(completeTable, fadeIn(.3f)),
            targeting(completeTable, touchable(Touchable.enabled))
        ));
    }

    @Override
    public void captureKeyboardFocus() {

    }

    @Override
    public void finishAnimation() {

    }

    public void showCompletePanel() {
        clearActions();
        completePanel.populate(false);
        generatingPanel.setColor(CLEAR_WHITE);
        completeTable.setColor(Color.WHITE);
        completeTable.setTouchable(Touchable.enabled);
    }
}
