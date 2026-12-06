package com.shoestore.config;

import com.shoestore.entity.*;
import com.shoestore.repository.CategoryRepository;
import com.shoestore.repository.ProductImageRepository;
import com.shoestore.repository.ProductRepository;
import com.shoestore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(CategoryRepository categoryRepository,
                      ProductRepository productRepository,
                      ProductImageRepository productImageRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User defaultAdmin = seedAdminUser();
        seedCategoriesAndProducts(defaultAdmin);
    }

    private void seedCategoriesAndProducts(User defaultAdmin) {
        Category sneakers = getOrCreateCategory("Sneakers");
        Category running = getOrCreateCategory("Running Shoes");
        Category formal = getOrCreateCategory("Formal Shoes");
        Category sandals = getOrCreateCategory("Sandals & Slippers");
        Category boots = getOrCreateCategory("Boots");

        int added = 0;

        // Sneakers
        added += seedProductIfMissing("Nike Air Force 1 '07", "Nike",
                "Iconic classic streetwear sneaker featuring pristine crisp leather and Air-Sole cushioning.",
                new BigDecimal("8995.00"), 45, sneakers, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1584735935682-2f2b69dff9d2?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Adidas Originals Stan Smith", "Adidas",
                "Timeless clean design made with premium recycled materials and signature perforated stripes.",
                new BigDecimal("6999.00"), 30, sneakers, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1607522370275-f14206abe5d3?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Jordan Air 1 Mid Bred", "Nike",
                "Heritage basketball-inspired high-top sneaker in bold black and crimson leather with Air cushioning.",
                new BigDecimal("13995.00"), 22, sneakers, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1552346154-21d32810aba3?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1579338559194-a162d19bf842?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Puma RS-X Reinvention", "Puma",
                "Chunky retro-future streetwear sneaker with Running System midsole comfort and breathable mesh panels.",
                new BigDecimal("8499.00"), 28, sneakers, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1595341888016-a392ef81b7de?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1551107696-a4b0c5a0d9a2?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Vans Old Skool Burgundy", "Vans",
                "Classic low-top skate shoe crafted with durable suede and canvas uppers and signature waffle outsole.",
                new BigDecimal("5499.00"), 40, sneakers, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1542280756-74b2f55e73ab?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("New Balance 9060 Suede", "New Balance",
                "Sculpted dual-density ABZORB and SBS cushioned lifestyle sneaker in crisp neutral suede tones.",
                new BigDecimal("11499.00"), 24, sneakers, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1600185365483-26d7a4cc7519?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=800&auto=format&fit=crop&q=80"
                ));

        // Running Shoes
        added += seedProductIfMissing("Nike ZoomX Vaporfly NEXT% 3", "Nike",
                "Elite road-racing marathon shoe with carbon fiber flyplate and responsive ZoomX foam.",
                new BigDecimal("19995.00"), 20, running, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Adidas Ultraboost Light", "Adidas",
                "Ultimate long-distance running shoe with ultra-light Boost technology and Primeknit upper.",
                new BigDecimal("14999.00"), 35, running, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1582588678413-dbf45f4823e9?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1539185441755-769473a23570?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Nike Pegasus 40 Flyknit", "Nike",
                "Springy everyday road runner with breathable engineered mesh and twin Zoom Air units.",
                new BigDecimal("11895.00"), 32, running, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Nike SuperRep Volt Trainer", "Nike",
                "High-energy HIIT and agility training shoe featuring responsive forefoot cushioning and wide stability heel.",
                new BigDecimal("10495.00"), 26, running, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1562183241-b937e95585b6?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Asics Gel-Nimbus Stealth", "Asics",
                "Plush neutral distance trainer with PureGEL shock absorption and FF BLAST PLUS ECO foam.",
                new BigDecimal("13499.00"), 20, running, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1605348532760-6753d2c43329?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1588361861040-ac9b1018f6d5?w=800&auto=format&fit=crop&q=80"
                ));

        // Formal Shoes
        added += seedProductIfMissing("Clarks Oxford Cap-Toe Derby", "Clarks",
                "Handcrafted Italian full-grain leather dress shoe with Goodyear welted leather sole.",
                new BigDecimal("11999.00"), 25, formal, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Allen Edmonds Park Avenue", "Allen Edmonds",
                "Refined formal dress oxford shoes built for boardroom elegance and long-lasting comfort.",
                new BigDecimal("15499.00"), 15, formal, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1560343090-f0409e92791a?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1449505278894-297fdb3edbc1?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Cole Haan Wingtip Suede Brogue", "Cole Haan",
                "Detailed tan suede wingtip brogue oxford paired with lightweight cushioned formal sole.",
                new BigDecimal("12999.00"), 18, formal, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1616663308968-58162d332720?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1726293428190-edf97cfa5219?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Johnston Bordeaux Leather Derby", "Johnston & Murphy",
                "Rich burgundy pebbled full-grain calfskin formal derby crafted for tailored occasions.",
                new BigDecimal("13499.00"), 16, formal, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1641893843833-a006778dc00b?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Bass Weejuns Gloss Penny Loafer", "G.H. Bass",
                "Slip-on polished black leather penny loafer with hand-stitched moc toe and lugged formal sole.",
                new BigDecimal("9999.00"), 25, formal, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1760616172899-0681b97a2de3?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=800&auto=format&fit=crop&q=80"
                ));

        // Sandals & Slippers
        added += seedProductIfMissing("Birkenstock Arizona Birko-Flor", "Birkenstock",
                "Legendary two-strap slide sandal with anatomical cork-latex footbed and soft suede lining.",
                new BigDecimal("4990.00"), 50, sandals, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1603808033192-082d6919d3e1?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1603487742131-4160ec999306?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Birkenstock Taupe Suede Slide", "Birkenstock",
                "Contoured natural cork footbed slipper with velvety stone-taupe suede straps and metal buckles.",
                new BigDecimal("6499.00"), 42, sandals, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1603487742131-4160ec999306?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1603808033192-082d6919d3e1?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Havaianas Coastal Flip-Flop", "Havaianas",
                "Lightweight flexible Brazilian rubber beach flip-flop engineered for wet and dry grip.",
                new BigDecimal("2199.00"), 60, sandals, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1747493159463-09ccf7c0e7c4?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1603487742131-4160ec999306?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Aldo Ivory Block-Heel Mule", "Aldo",
                "Minimalist open-toe ivory leather mule sandal with sculpted architectural heel.",
                new BigDecimal("5799.00"), 28, sandals, defaultAdmin,
                Arrays.asList(
                        "https://plus.unsplash.com/premium_photo-1711051513016-72baa1035293?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?w=800&auto=format&fit=crop&q=80"
                ));

        // Boots
        added += seedProductIfMissing("Timberland 6-Inch Premium Boot", "Timberland",
                "Rugged waterproof nubuck leather combat boots built for outdoor durability and cold weather.",
                new BigDecimal("13999.00"), 30, boots, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1520639888713-7851133b1ed0?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1542838132-92c53300491e?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Red Wing Heritage Iron Ranger", "Red Wing",
                "Iconic American work boot crafted from thick amber harness leather with Vibram 430 mini-lug sole.",
                new BigDecimal("22500.00"), 18, boots, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1508296695146-257a814070b4?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1512374382149-233c42b6683b?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Thursday Captain Espresso Boot", "Thursday Boot Co.",
                "Handcrafted Goodyear-welted dark espresso full-grain leather cap-toe lace-up boot.",
                new BigDecimal("16999.00"), 20, boots, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1608256246200-53e635b5b65f?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1638247025967-b4e38f787b76?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Nike Lunar Force 1 Duckboot", "Nike",
                "All-weather olive water-repellent winter boot with studded traction outsole and Air cushioning.",
                new BigDecimal("14995.00"), 24, boots, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1529810313688-44ea1c2d81d3?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1520639888713-7851133b1ed0?w=800&auto=format&fit=crop&q=80"
                ));

        added += seedProductIfMissing("Blundstone Classic Ankle Boot", "Blundstone",
                "Supple tan pull-on leather ankle boot with stacked wooden heel and cushioned footbed.",
                new BigDecimal("14499.00"), 22, boots, defaultAdmin,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1531310197839-ccf54634509e?w=800&auto=format&fit=crop&q=80",
                        "https://images.unsplash.com/photo-1508296695146-257a814070b4?w=800&auto=format&fit=crop&q=80"
                ));

        if (added > 0) {
            log.info("Seeded {} additional shoe products successfully (total catalog size: {}).", added, productRepository.count());
        } else {
            log.info("All catalog shoe products already present (total: {}).", productRepository.count());
        }
    }

    private Category getOrCreateCategory(String name) {
        return categoryRepository.findByCategoryName(name)
                .orElseGet(() -> categoryRepository.save(Category.builder().categoryName(name).build()));
    }

    private int seedProductIfMissing(String name, String brand, String description,
                                     BigDecimal price, int stock, Category category, User createdBy,
                                     List<String> imageUrls) {
        if (productRepository.existsByNameIgnoreCase(name)) {
            return 0;
        }
        createProductWithImages(name, brand, description, price, stock, category, createdBy, imageUrls);
        return 1;
    }

    private void createProductWithImages(String name, String brand, String description,
                                         BigDecimal price, int stock, Category category, User createdBy,
                                         List<String> imageUrls) {
        Product product = Product.builder()
                .name(name)
                .brand(brand)
                .description(description)
                .price(price)
                .stock(stock)
                .category(category)
                .isActive(true)
                .build();
        product.setCreatedBy(createdBy);
        Product saved = productRepository.save(product);

        for (String url : imageUrls) {
            ProductImage img = ProductImage.builder()
                    .product(saved)
                    .imageUrl(url)
                    .build();
            productImageRepository.save(img);
        }
    }

    private User seedAdminUser() {
        return userRepository.findByUsername("admin").orElseGet(() -> {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@shoestore.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .build();
            User saved = userRepository.save(admin);
            log.info("Seeded default admin user: admin / Admin@123");
            return saved;
        });
    }
}
