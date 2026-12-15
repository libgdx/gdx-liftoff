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

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.ray3k.stripe.CollapsibleGroup;
import com.ray3k.stripe.CollapsibleGroup.CollapseType;

import static gdx.liftoff.Main.*;

/**
 * The loading animation displayed before the project is generated
 */
public class GeneratingPanel extends Table implements Panel {
    public GeneratingPanel(boolean fullscreen) {
        populate(fullscreen);
    }

    @Override
    public void populate(boolean fullscreen) {
        //animation image
        Image image = new Image(skin, "loading-anim");
        add(image);

        row();
        CollapsibleGroup collapsibleGroup = new CollapsibleGroup(CollapseType.HORIZONTAL);
        add(collapsibleGroup).growX().spaceTop(SPACE_HUGE);

        //generating text big
        Label label = new Label(prop.getProperty("generating"), skin, "button-big");
        label.setAlignment(Align.center);
        collapsibleGroup.addActor(label);

        //generating text small
        label = new Label(prop.getProperty("generating"), skin, "button-mid");
        label.setAlignment(Align.center);
        collapsibleGroup.addActor(label);
    }

    @Override
    public void captureKeyboardFocus() {

    }
}
