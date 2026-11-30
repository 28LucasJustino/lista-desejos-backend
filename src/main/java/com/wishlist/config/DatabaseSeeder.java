package com.wishlist.config;

import com.wishlist.model.*;
import com.wishlist.repository.UserRepository;
import com.wishlist.repository.WishItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final WishItemRepository wishItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(UserRepository userRepository, WishItemRepository wishItemRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.wishItemRepository = wishItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Criar ou Atualizar Usuário Administrador
        User admin = userRepository.findByEmail("admin@wishlist.com.br").orElse(null);
        if (admin == null) {
            admin = new User("Administrador", "admin@wishlist.com.br", passwordEncoder.encode("admin123"), Role.ADMIN);
            userRepository.save(admin);
        } else {
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        // 2. Criar ou Atualizar Usuário Lucas
        User lucas = userRepository.findByEmail("lucas@wishlist.com.br").orElse(null);
        if (lucas == null) {
            lucas = new User("Lucas", "lucas@wishlist.com.br", passwordEncoder.encode("lucas123"), Role.USER);
            userRepository.save(lucas);
        }

        // 3. Criar ou Atualizar Usuário Demo
        User demo = userRepository.findByEmail("demo@wishlist.io").orElse(null);
        if (demo == null) {
            demo = new User("Lucas", "demo@wishlist.io", passwordEncoder.encode("password123"), Role.USER);
            demo = userRepository.save(demo);
        }

        // 4. Limpar itens de teste sem imagem
        List<WishItem> all = wishItemRepository.findAll();
        for (WishItem item : all) {
            if (item.getTitle().equalsIgnoreCase("Test Item") || item.getImageUrl() == null || item.getImageUrl().isEmpty()) {
                wishItemRepository.delete(item);
            }
        }

        // 5. Popular com 30 itens reais se a lista tiver menos de 20 itens
        long currentCount = wishItemRepository.count();
        if (currentCount < 20) {
            final User owner = demo;
            List<WishItem> seedItems = createRealisticItems(owner);
            wishItemRepository.saveAll(seedItems);
        }
    }

    private List<WishItem> createRealisticItems(User owner) {
        List<WishItem> list = new ArrayList<>();

        // 1 - Tecnologia & Setup
        list.add(item(owner, "Apple Studio Display 27'' Retina 5K",
                "Monitor 5K de 27 polegadas com resolução de 5120x2880, vidro nanotexturizado, câmera ultra-angular de 12 MP com Palco Central e sistema de som de seis alto-falantes.",
                "https://www.apple.com/br/studio-display/",
                "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("16599.00"), Priority.HIGH, ItemStatus.PENDING,
                "Apple Store", "Frete Grátis • Entrega em 2 dias", "Tecnologia"));

        list.add(item(owner, "MacBook Pro 16'' M3 Max",
                "Configurado com chip M3 Max de 16 núcleos de CPU, 40 núcleos de GPU, 64 GB de memória unificada e SSD veloz de 1 TB em acabamento Preto-Espacial.",
                "https://www.apple.com/br/macbook-pro/",
                "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("32999.00"), Priority.HIGH, ItemStatus.PENDING,
                "Apple Store", "Frete Grátis • Entrega em 3 dias úteis", "Tecnologia"));

        list.add(item(owner, "Teclado Mecânico Keychron Q1 Pro",
                "Teclado custom sem fio 75% em corpo sólido de alumínio usinado CNC, suporte QMK/VIA, switches pré-lubrificados e teclas double-shot PBT.",
                "https://www.keychron.com",
                "https://images.unsplash.com/photo-1595225476474-87563907a212?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1499.00"), Priority.HIGH, ItemStatus.RESERVED,
                "KaBuM!", "Frete Grátis Prime • Chega amanhã", "Setup"));

        list.add(item(owner, "Mouse Logitech MX Master 3S Graphite",
                "Mouse ergonômico de alta precisão com sensor Darkfield de 8.000 DPI, cliques silenciosos e roda de rolagem eletromagnética MagSpeed.",
                "https://www.logitech.com",
                "https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("649.90"), Priority.MEDIUM, ItemStatus.PURCHASED,
                "Amazon Brasil", "Frete Grátis Prime • Entrega Amanhã", "Setup"));

        list.add(item(owner, "Auscultadores Sony WH-1000XM5 Midnight Black",
                "Cancelamento de ruído ativo referência de mercado com processador V1, suporte ao codec LDAC e até 30 horas de autonomia de bateria.",
                "https://www.sony.com.br",
                "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("2299.90"), Priority.HIGH, ItemStatus.PURCHASED,
                "Amazon Brasil", "Frete Grátis • 2 dias úteis", "Tecnologia"));

        list.add(item(owner, "Monitor Dell UltraSharp 32'' 4K UHD U3223QE",
                "Painel IPS Black com taxa de contraste de 2.000:1, hub USB-C com entrega de energia de 90 W, 98% DCI-P3 e calibração de fábrica.",
                "https://www.dell.com/pt-br",
                "https://images.unsplash.com/photo-1585792180666-f7347c490ee2?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("4999.00"), Priority.HIGH, ItemStatus.PENDING,
                "Dell Store", "Frete Grátis • 5 dias úteis", "Setup"));

        list.add(item(owner, "Console PlayStation 5 Pro 2TB",
                "Console com arquitetura gráfica avançada, PlayStation Spectral Super Resolution (PSSR), Ray Tracing avançado e armazenamento de 2 TB.",
                "https://www.playstation.com",
                "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("6999.00"), Priority.HIGH, ItemStatus.RESERVED,
                "KaBuM!", "Frete Grátis • 3 dias úteis", "Tecnologia"));

        list.add(item(owner, "Nintendo Switch OLED - Edição Especial",
                "Tela vibrante OLED de 7 polegadas, suporte ajustável amplo, base com porta LAN com fio integrada e 64 GB de memória interna.",
                "https://www.nintendo.com/pt-br/",
                "https://images.unsplash.com/photo-1578303512597-81e6cc155b3e?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("2199.00"), Priority.MEDIUM, ItemStatus.PURCHASED,
                "Mercado Livre", "Frete Grátis Full • Chega amanhã", "Tecnologia"));

        list.add(item(owner, "iPad Pro 11'' M4 OLED",
                "Design ultrafino de 5,3 mm, display Ultra Retina XDR com tecnologia Tandem OLED inovadora e chip Apple M4 para desempenho profissional.",
                "https://www.apple.com/br/ipad-pro/",
                "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("11299.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "Apple Store", "Frete Grátis • 2 dias", "Tecnologia"));

        list.add(item(owner, "Kindle Oasis 32GB Grafite",
                "Leitor de e-books premium com tela antirreflexo de 300 ppi, iluminação embutida ajustável com luz âmbar e botões dedicados de virada de página.",
                "https://www.amazon.com.br",
                "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1349.00"), Priority.LOW, ItemStatus.PURCHASED,
                "Amazon Brasil", "Frete Grátis Prime • Entrega Amanhã", "Tecnologia"));

        // 2 - Casa, Ergonomia & Café
        list.add(item(owner, "Cadeira Herman Miller Aeron Grafite (Tamanho B)",
                "O ícone supremo do design ergonômico, com suspensão Pellicle 8Z respirável, mecanismo PostureFit SL e ajustes finos de tensão e inclinação.",
                "https://www.hermanmiller.com",
                "https://images.unsplash.com/photo-1580481077194-c11f71589d81?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("11890.00"), Priority.HIGH, ItemStatus.PENDING,
                "Herman Miller Store", "Frete Especial • 7 dias úteis", "Casa & Café"));

        list.add(item(owner, "Máquina de Café Espresso De'Longhi Dedica Deluxe",
                "Corpo elegante em aço escovado compacto de 15 cm de largura, bomba profissional italiana de 15 bar e sistema cappuccino ajustável.",
                "https://www.delonghi.com",
                "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1899.90"), Priority.MEDIUM, ItemStatus.PENDING,
                "Amazon Brasil", "Frete Grátis Prime • 2 dias", "Casa & Café"));

        list.add(item(owner, "Moedor de Café Manual Timemore Chestnut C3 PRO",
                "Mós de corte cônico em aço inoxidável S2C de alta precisão, rolamento duplo de esferas e corpo usinado em liga de alumínio acetinado.",
                "https://www.timemore.com",
                "https://images.unsplash.com/photo-1509042239860-f550ce710b93?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("489.00"), Priority.LOW, ItemStatus.PURCHASED,
                "Mercado Livre", "Frete Grátis Full • Entrega Amanhã", "Casa & Café"));

        list.add(item(owner, "Fita LED Inteligente Philips Hue 2 Metros",
                "Iluminação atmosférica indireta com 16 milhões de cores, sincronização com música e tela, compatível com Apple HomeKit e Alexa.",
                "https://www.philips-hue.com",
                "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("599.00"), Priority.LOW, ItemStatus.RESERVED,
                "Amazon Brasil", "Frete Grátis Prime • 2 dias", "Setup"));

        list.add(item(owner, "Caixa de Som Inteligente Apple HomePod 2ª Geração",
                "Áudio computacional de alta fidelidade com graves profundos, suporte a Áudio Espacial com Dolby Atmos e hub integrado para Casa Inteligente.",
                "https://www.apple.com/br/homepod-2nd-generation/",
                "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("2999.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "Apple Store", "Frete Grátis • 3 dias", "Tecnologia"));

        list.add(item(owner, "Luminária de Monitor BenQ ScreenBar Halo",
                "Barra de luz LED montada sobre o monitor com iluminação frontal e traseira equilibrada, controle sem fio circular e ajuste de temperatura de cor.",
                "https://www.benq.com",
                "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1290.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "KaBuM!", "Frete Grátis • 4 dias úteis", "Setup"));

        // 3 - Fotografia & Acessórios
        list.add(item(owner, "Câmera Mirrorless Fujifilm X-T5 Corpo Preto",
                "Sensor X-Trans CMOS 5 HR de 40,2 megapixels, estabilização interna de imagem de 7 stops (IBIS), dial analógico clássico e simulações de filme lendárias.",
                "https://fujifilm-x.com",
                "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("12499.00"), Priority.HIGH, ItemStatus.PENDING,
                "Amazon Brasil", "Frete Grátis Especial • 4 dias", "Tecnologia"));

        list.add(item(owner, "Lente Prime Fujifilm XF 33mm f/1.4 R LM WR",
                "Lente fixa prime padrão com abertura ultraluminosa f/1.4, foco automático por motor linear rápido e selamento completo contra poeira e intempéries.",
                "https://fujifilm-x.com",
                "https://images.unsplash.com/photo-1617005082133-548c4dd27f35?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("4990.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "Mercado Livre", "Frete Grátis • 3 dias úteis", "Tecnologia"));

        list.add(item(owner, "Microfone Shure SM7B Cardioide Dinâmico",
                "O microfone vocal de estúdio mais reverenciado para podcasts e streaming, com resposta de frequência suave e ampla e blindagem eletromagnética.",
                "https://www.shure.com",
                "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("3499.00"), Priority.MEDIUM, ItemStatus.RESERVED,
                "KaBuM!", "Frete Grátis • 3 dias", "Setup"));

        list.add(item(owner, "Interface de Áudio Elgato Wave XLR",
                "Interface compacta para microfones XLR com pré-amplificador ultra silencioso de até 75 dB de ganho e integração nativa com Wave Link.",
                "https://www.elgato.com",
                "https://images.unsplash.com/photo-1598488035139-bdbb2231ce04?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1199.00"), Priority.LOW, ItemStatus.PURCHASED,
                "Amazon Brasil", "Frete Grátis Prime • Entrega Amanhã", "Setup"));

        // 4 - Vestuário & Relógios
        list.add(item(owner, "Relógio Automático Tissot PRX Powermatic 80",
                "Design icônico da década de 70 em caixa de aço acetinado com mostrador azul waffle, pulseira integrada e reserva de marcha impressionante de 80 horas.",
                "https://www.tissotwatches.com",
                "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("4890.00"), Priority.HIGH, ItemStatus.PENDING,
                "Vivara", "Frete Grátis com Seguro • 3 dias", "Moda"));

        list.add(item(owner, "Mochila Bellroy Transit Backpack Plus 38L",
                "Mochila minimalista para viagens e trabalho urbano diário, compartimento para laptop de 16'', tecido resistente à água e bolsos inteligentes ocultos.",
                "https://bellroy.com",
                "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1850.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "Amazon Brasil", "Frete Grátis • 5 dias úteis", "Moda"));

        list.add(item(owner, "Tênis Nike Air Jordan 1 Retro High OG",
                "Silhueta clássica de basquete em couro legítimo texturizado, amortecimento Air encapsulado e sola de borracha durável com ponto de giro.",
                "https://www.nike.com.br",
                "https://images.unsplash.com/photo-1552346154-21d32810aba3?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("1299.99"), Priority.HIGH, ItemStatus.PURCHASED,
                "Nike Brasil", "Frete Grátis para Membros • 2 dias", "Moda"));

        list.add(item(owner, "Jaqueta Corta-Vento The North Face Mountain Light",
                "Tecnologia Futurelight impermeável e respirável de 3 camadas, costuras 100% seladas e capuz ajustável para máxima proteção em viagens.",
                "https://www.thenorthface.com.br",
                "https://images.unsplash.com/photo-1544441893-675973e31985?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("2190.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "The North Face Store", "Frete Grátis • 3 dias úteis", "Moda"));

        list.add(item(owner, "Óculos de Sol Ray-Ban Wayfarer Classic Polarizado",
                "Armação atemporal em acetato preto polido com lentes verdes clássicas G-15 de cristal com proteção UV total e polarização anti-reflexo.",
                "https://www.ray-ban.com/brazil",
                "https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("980.00"), Priority.LOW, ItemStatus.PURCHASED,
                "Ray-Ban Store", "Frete Grátis • Entrega em 2 dias", "Moda"));

        // 5 - Livros & Edições de Colecionador
        list.add(item(owner, "Box Especial Trilogia Duna - Frank Herbert (Capa Dura)",
                "Edição de luxo com corte colorido, ilustrações originais, tradução primorosa e extras com mapas estelares e glossário dos Fremen de Arrakis.",
                "https://www.amazon.com.br",
                "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("249.90"), Priority.LOW, ItemStatus.PURCHASED,
                "Amazon Brasil", "Frete Grátis Prime • Entrega Amanhã", "Livros"));

        list.add(item(owner, "O Design do Dia a Dia - Don Norman (Edição Revista)",
                "A obra-prima sobre usabilidade, experiência do usuário e psicologia do design cognitivo de produtos físicos e digitais do cotidiano.",
                "https://www.amazon.com.br",
                "https://images.unsplash.com/photo-1497633762265-9d179a990aa6?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("79.90"), Priority.LOW, ItemStatus.PURCHASED,
                "Amazon Brasil", "Frete Grátis Prime • Entrega Amanhã", "Livros"));

        list.add(item(owner, "Designing Data-Intensive Applications - Martin Kleppmann",
                "O guia definitivo sobre sistemas distribuídos, confiabilidade de dados, partições, consenso Paxos/Raft e arquiteturas modernas de software.",
                "https://www.oreilly.com",
                "https://images.unsplash.com/photo-1532012164546-f432f2e3777f?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("289.00"), Priority.MEDIUM, ItemStatus.PENDING,
                "Amazon Brasil", "Frete Grátis Prime • 2 dias", "Livros"));

        list.add(item(owner, "Cafeteira Prensa Francesa Bodum Chambord 1L",
                "Vidro borossilicato resistente a choque térmico com estrutura em latão cromado durável, filtro de malha em aço inox em três partes.",
                "https://www.bodum.com",
                "https://images.unsplash.com/photo-1517256064527-09c73fc73e38?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("389.00"), Priority.LOW, ItemStatus.RESERVED,
                "Tok&Stok", "Frete R$ 18,90 • 4 dias úteis", "Casa & Café"));

        list.add(item(owner, "Garrafa Térmica Stanley The Quencher H2.0 FlowState 1.18L",
                "Construção em aço inoxidável 18/8 livre de BPA com isolamento a vácuo de parede dupla, tampa avançada com três posições e canudo reutilizável.",
                "https://www.stanley-pmi.com.br",
                "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=800&auto=format&fit=crop&q=80",
                new BigDecimal("315.00"), Priority.LOW, ItemStatus.PURCHASED,
                "Stanley Brasil", "Frete Grátis • 3 dias úteis", "Casa & Café"));

        return list;
    }

    private WishItem item(User owner, String title, String description, String url, String imageUrl,
                          BigDecimal price, Priority priority, ItemStatus status,
                          String store, String shippingInfo, String category) {
        WishItem item = new WishItem();
        item.setUser(owner);
        item.setTitle(title);
        item.setDescription(description);
        item.setUrl(url);
        item.setImageUrl(imageUrl);
        item.setEstimatedPrice(price);
        item.setPriority(priority);
        item.setStatus(status);
        item.setStore(store);
        item.setShippingInfo(shippingInfo);
        item.setCategory(category);
        return item;
    }
}
