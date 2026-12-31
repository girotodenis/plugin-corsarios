package com.dsg.corsarios.plugin;

import com.dsg.corsarios.java2d.CorsariosScreenController;
import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.ScreenProvider;
import org.pf4j.Extension;

import java.util.List;

/**
 * Registra a tela central unica {@code corsarios.tela} ("Corsários vs Bucaneiros") no grupo Jogos.
 * O controller e criado sob demanda por {@code factory()} e vinculado a sessao viva do plugin.
 */
@Extension
public class CorsariosScreenProvider implements ScreenProvider {

    @Inject
    private PluginServices services;

    @Override
    public List<ScreenDefinition> screens() {
        return List.of(ScreenDefinition.builder()
                .id("corsarios.tela")
                .title("Corsários vs Bucaneiros")
                .group("Jogos")
                .order(10)
                .iconDescription("FileChooser.detailsViewIcon")
                .factory(() -> new CorsariosScreenController(HostAdapter.of(services).session()))
                .build());
    }
}
