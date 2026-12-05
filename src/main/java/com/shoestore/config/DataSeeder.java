package com.shoestore.config;

import com.shoestore.entity.*;
import com.shoestore.repository.CategoryRepository;
import com.shoestore.repository.ProductImageRepository;
import com.shoestore.repository.ProductRepository;
import com.shoestore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DataSeeder.class);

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
        if (categoryRepository.count() > 0 && productRepository.count() > 0) {
            log.info("Categories and products already present, skipping seeding.");
            return;
        }

        log.info("Seeding shoe store categories and products...");

        Category sneakers = getOrCreateCategory("Sneakers");
        Category running = getOrCreateCategory("Running Shoes");
        Category formal = getOrCreateCategory("Formal Shoes");
        Category sandals = getOrCreateCategory("Sandals & Slippers");
        Category boots = getOrCreateCategory("Boots");

        if (productRepository.count() == 0) {
            createProductWithImages("Nike Air Force 1 '07", "Nike",
                    "Iconic classic streetwear sneaker featuring pristine crisp leather and Air-Sole cushioning.",
                    new BigDecimal("8995.00"), 45, sneakers, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1584735935682-2f2b69dff9d2?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Adidas Originals Stan Smith", "Adidas",
                    "Timeless clean design made with premium recycled materials and signature perforated stripes.",
                    new BigDecimal("6999.00"), 30, sneakers, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1607522370275-f14206abe5d3?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Nike ZoomX Vaporfly NEXT% 3", "Nike",
                    "Elite road-racing marathon shoe with carbon fiber flyplate and responsive ZoomX foam.",
                    new BigDecimal("19995.00"), 20, running, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Adidas Ultraboost Light", "Adidas",
                    "Ultimate long-distance running shoe with ultra-light Boost technology and Primeknit upper.",
                    new BigDecimal("14999.00"), 35, running, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1582588678413-dbf45f4823e9?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1539185441755-769473a23570?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Clarks Oxford Cap-Toe Derby", "Clarks",
                    "Handcrafted Italian full-grain leather dress shoe with Goodyear welted leather sole.",
                    new BigDecimal("11999.00"), 25, formal, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Allen Edmonds Park Avenue", "Allen Edmonds",
                    "Refined formal dress oxford shoes built for boardroom elegance and long-lasting comfort.",
                    new BigDecimal("15499.00"), 15, formal, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1560343090-f0409e92791a?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1449505278894-297fdb3edbc1?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Birkenstock Arizona Birko-Flor", "Birkenstock",
                    "Legendary two-strap slide sandal with anatomical cork-latex footbed and soft suede lining.",
                    new BigDecimal("4990.00"), 50, sandals, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1603808033192-082d6919d3e1?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1608256246200-53e635b5b65f?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Timberland 6-Inch Premium Boot", "Timberland",
                    "Rugged waterproof nubuck leather combat boots built for outdoor durability and cold weather.",
                    new BigDecimal("13999.00"), 30, boots, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1520639888713-7851133b1ed0?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1542838132-92c53300491e?w=800&auto=format&fit=crop&q=80"
                    ));

            createProductWithImages("Red Wing Heritage Iron Ranger", "Red Wing",
                    "Iconic American work boot crafted from thick amber harness leather with Vibram 430 mini-lug sole.",
                    new BigDecimal("22500.00"), 18, boots, defaultAdmin,
                    Arrays.asList(
                            "https://images.unsplash.com/photo-1508296695146-257a814070b4?w=800&auto=format&fit=crop&q=80",
                            "https://images.unsplash.com/photo-1512374382149-233c42b6683b?w=800&auto=format&fit=crop&q=80"
                    ));

            log.info("Seeded 9 shoe products successfully.");
        }
    }

    private Category getOrCreateCategory(String name) {
        return categoryRepository.findByCategoryName(name)
                .orElseGet(() -> categoryRepository.save(Category.builder().categoryName(name).build()));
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
