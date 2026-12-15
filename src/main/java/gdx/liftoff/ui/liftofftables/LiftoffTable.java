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

/**
 * LiftoffTables are used in the normal workflow of the app. These participate in the animations initiated in the
 * RootTable. The abstract methods allow the tables to respond to requests to capture the keyboard focus and to finish
 * any internal animations early.
 */
public abstract class LiftoffTable extends Table {
    public abstract void captureKeyboardFocus();

    public abstract void finishAnimation();

    public abstract void populate();
}
