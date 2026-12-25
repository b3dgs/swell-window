/*
 * Copyright (C) 2013-2026 Byron 3D Games Studio (www.b3dgs.com) Pierre-Alexandre (contact@b3dgs.com)
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.b3dgs.swellwindow.screen;

import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.screen.skill.SkillGrid;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The skills of the character by field (REQ-04), under its tab: how far each one is, what the session of the day gave,
 * and what each changes in the play. Going back goes to the character.
 */
final class SkillScreen extends PreparationScreen
{
    /** Identifier of the button that goes back to the character. */
    static final String BACK_BUTTON = "back";

    /** The skills. */
    private final SkillGrid grid;

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    SkillScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.CHARACTER);
        final Skills skills = career.getCharacter().skills();
        grid = new SkillGrid(texts, skills, career.getProgress().map(CareerProgress::before).orElse(skills), skills);
        SkillGrid.addTo(page, ROW_CONTENT);
        addMove(BACK_BUTTON, OWN_BUTTON, FlowMove.CHARACTER);
    }

    @Override
    String getFirstFocus()
    {
        return SkillGrid.FIRST;
    }

    @Override
    void back()
    {
        flow.ask(FlowMove.CHARACTER);
    }

    @Override
    void composeContent(ScreenCanvas target)
    {
        composeTitle(target,
                     ScreenLayout.TITLE_TOP,
                     career.isFading() ? texts.get("skill.fading", Integer.toString(career.getIdleDays()))
                                       : texts.get("action.skills"));
        grid.compose(target, page.getFocus().orElse(""));
    }
}
