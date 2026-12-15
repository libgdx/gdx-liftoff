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

package gdx.liftoff.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.ray3k.stripe.CollapsibleGroup;
import com.ray3k.stripe.CollapsibleGroup.CollapseType;
import gdx.liftoff.ui.dialogs.ConfirmResetUserData;

import static gdx.liftoff.Main.*;

/**
 * A simple table to overlay the rest of the UI. This contains the maximize button and version. It implements a reactive
 * layout which only display the widgets if the window is large enough to show the root table at its preferred size with
 * some padding.
 */
public class OverlayTable extends Table {
    public OverlayTable() {
        pad(SPACE_MEDIUM);

        CollapsibleGroup dualCollapsibleGroup = new CollapsibleGroup(CollapseType.BOTH);
        add(dualCollapsibleGroup).grow();

        //a content container that only cares about the minHeight
        Container<Actor> container = new Container<>();
        container.minSize(0, ROOT_TABLE_PREF_HEIGHT + 70);
        container.fill();
        dualCollapsibleGroup.addActor(container);
        container.setActor(createContentTable());

        //a content container that only cares about the minWidth
        container = new Container<>();
        container.minSize(ROOT_TABLE_PREF_WIDTH + 140, 0);
        container.fill();
        dualCollapsibleGroup.addActor(container);
        container.setActor(createContentTable());

        dualCollapsibleGroup.addActor(createMinimalistTable());
    }

    private Table createContentTable() {
        Table table = new Table();

        Button button = new Button(skin, "reload");
        table.add(button).expand().top().right();
        addTooltip(button, Align.left, prop.getProperty("reset"));
        addHandListener(button);
        onChange(button, ConfirmResetUserData::showDialog);

        //version
        table.row();
        Label label = new Label("v" + prop.getProperty("liftoffVersion"), skin);
        table.add(label).expand().bottom().right();

        return table;
    }

    private Table createMinimalistTable() {
        Table table = new Table();

        Button button = new Button(skin, "reload");
        table.add(button).expand().top().right();
        addTooltip(button, Align.left, prop.getProperty("reset"));
        addHandListener(button);
        onChange(button, ConfirmResetUserData::showDialog);
        return table;
    }

    public void fadeOut() {
        addAction(Actions.fadeOut(.5f));
    }

    public void fadeIn() {
        addAction(Actions.fadeIn(.5f));
    }
}
