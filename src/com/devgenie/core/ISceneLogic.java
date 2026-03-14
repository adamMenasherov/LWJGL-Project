package com.devgenie.core;

import com.devgenie.core.Inputs.MouseInput;

public interface ISceneLogic {
    void init() throws Exception;
    void input();
    void update(float interval, MouseInput mouseInput);
    void render() throws Exception;
    void cleanup();
}
