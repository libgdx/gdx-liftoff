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
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.ray3k.stripe.CollapsibleGroup;
import com.ray3k.stripe.CollapsibleGroup.CollapseType;

import static gdx.liftoff.Main.*;

/**
 * A table containing the logo image and version. It is resizable, hiding elements as necessary to fit in smaller
 * spaces.
 */
public class LogoWidget extends Table {
    public LogoWidget(boolean showVersion) {
        CollapsibleGroup verticalCollapsibleGroup = new CollapsibleGroup(CollapseType.VERTICAL);
        add(verticalCollapsibleGroup).minHeight(0);

        Container<Actor> container = new Container<>();
        container.minSize(260, 25).maxSize(300, 35).prefWidth(300);
        verticalCollapsibleGroup.addActor(container);

        //logo
        Image logoImage = new Image(skin, "title-small");
        logoImage.setScaling(Scaling.fit);
        container.setActor(logoImage);
        addTooltip(logoImage, Align.top, prop.getProperty("logoTip"));

        container = new Container<>();
        verticalCollapsibleGroup.addActor(container);

        row();
        verticalCollapsibleGroup = new CollapsibleGroup(CollapseType.VERTICAL);
        add(verticalCollapsibleGroup).minWidth(0).right();

        container = new Container<>();
        container.padTop(SPACE_MEDIUM);
        verticalCollapsibleGroup.addActor(container);

        if (showVersion) {
            //version
            Label label = new Label("v" + prop.getProperty("liftoffVersion"), skin);
            label.setEllipsis("...");
            container.setActor(label);

            container = new Container<>();
            verticalCollapsibleGroup.addActor(container);
        }
    }
}
