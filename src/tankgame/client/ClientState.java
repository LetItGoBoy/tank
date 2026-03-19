package tankgame.client;

import tankgame.game.model.InputState;
import tankgame.render.state.RenderState;

public final class ClientState {
    public final RenderState render = new RenderState();
    public final InputState input = new InputState();
}
