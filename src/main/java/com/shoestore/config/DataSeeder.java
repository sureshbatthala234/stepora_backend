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
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private record SeedShoe(String name, String brand, String description, String price, int stock,
                            Category category, List<String> images) {}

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

        List<String> snkImgs = List.of(
                "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1552346154-21d32810aba3?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1595341888016-a392ef81b7de?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1600185365483-26d7a4cc7519?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1579338559194-a162d19bf842?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1542280756-74b2f55e73ab?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1560769629-975ec94e6a86?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1587563871167-1ee9c731aefb?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1551107696-a4b0c5a0d9a2?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1556906781-9a412961c28c?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1588361861040-ac9b1018f6d5?w=800&auto=format&fit=crop&q=80"
        );
        List<String> runImgs = List.of(
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1582588678413-dbf45f4823e9?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1562183241-b937e95585b6?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1605348532760-6753d2c43329?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1515955656352-a1fa3ffcd111?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1539185441755-769473a23570?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=800&auto=format&fit=crop&q=80"
        );
        List<String> frmImgs = List.of(
                "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1560343090-f0409e92791a?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1616663308968-58162d332720?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1641893843833-a006778dc00b?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1760616172899-0681b97a2de3?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1449505278894-297fdb3edbc1?w=800&auto=format&fit=crop&q=80"
        );
        List<String> sndImgs = List.of(
                "https://images.unsplash.com/photo-1603808033192-082d6919d3e1?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1603487742131-4160ec999306?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1747493159463-09ccf7c0e7c4?w=800&auto=format&fit=crop&q=80",
                "https://plus.unsplash.com/premium_photo-1711051513016-72baa1035293?w=800&auto=format&fit=crop&q=80"
        );
        List<String> bootImgs = List.of(
                "https://images.unsplash.com/photo-1520639888713-7851133b1ed0?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1508296695146-257a814070b4?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1608256246200-53e635b5b65f?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1529810313688-44ea1c2d81d3?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1531310197839-ccf54634509e?w=800&auto=format&fit=crop&q=80",
                "https://images.unsplash.com/photo-1542838132-92c53300491e?w=800&auto=format&fit=crop&q=80"
        );

        List<SeedShoe> catalog = new ArrayList<>();

        // Initial 25 catalog shoes
        addCatalogEntry(catalog, "Nike Air Force 1 '07", "Nike", "Iconic classic streetwear sneaker featuring pristine crisp leather and Air-Sole cushioning.", "8995.00", 45, sneakers, snkImgs, 0);
        addCatalogEntry(catalog, "Adidas Originals Stan Smith", "Adidas", "Timeless clean design made with premium recycled materials and signature perforated stripes.", "6999.00", 30, sneakers, snkImgs, 1);
        addCatalogEntry(catalog, "Jordan Air 1 Mid Bred", "Nike", "Heritage basketball-inspired high-top sneaker in bold black and crimson leather with Air cushioning.", "13995.00", 22, sneakers, snkImgs, 2);
        addCatalogEntry(catalog, "Puma RS-X Reinvention", "Puma", "Chunky retro-future streetwear sneaker with Running System midsole comfort and breathable mesh panels.", "8499.00", 28, sneakers, snkImgs, 3);
        addCatalogEntry(catalog, "Vans Old Skool Burgundy", "Vans", "Classic low-top skate shoe crafted with durable suede and canvas uppers and signature waffle outsole.", "5499.00", 40, sneakers, snkImgs, 4);
        addCatalogEntry(catalog, "New Balance 9060 Suede", "New Balance", "Sculpted dual-density ABZORB and SBS cushioned lifestyle sneaker in crisp neutral suede tones.", "11499.00", 24, sneakers, snkImgs, 5);

        addCatalogEntry(catalog, "Nike ZoomX Vaporfly NEXT% 3", "Nike", "Elite road-racing marathon shoe with carbon fiber flyplate and responsive ZoomX foam.", "19995.00", 20, running, runImgs, 0);
        addCatalogEntry(catalog, "Adidas Ultraboost Light", "Adidas", "Ultimate long-distance running shoe with ultra-light Boost technology and Primeknit upper.", "14999.00", 35, running, runImgs, 1);
        addCatalogEntry(catalog, "Nike Pegasus 40 Flyknit", "Nike", "Springy everyday road runner with breathable engineered mesh and twin Zoom Air units.", "11895.00", 32, running, runImgs, 2);
        addCatalogEntry(catalog, "Nike SuperRep Volt Trainer", "Nike", "High-energy HIIT and agility training shoe featuring responsive forefoot cushioning and wide stability heel.", "10495.00", 26, running, runImgs, 4);
        addCatalogEntry(catalog, "Asics Gel-Nimbus Stealth", "Asics", "Plush neutral distance trainer with PureGEL shock absorption and FF BLAST PLUS ECO foam.", "13499.00", 20, running, runImgs, 6);

        addCatalogEntry(catalog, "Clarks Oxford Cap-Toe Derby", "Clarks", "Handcrafted Italian full-grain leather dress shoe with Goodyear welted leather sole.", "11999.00", 25, formal, frmImgs, 0);
        addCatalogEntry(catalog, "Allen Edmonds Park Avenue", "Allen Edmonds", "Refined formal dress oxford shoes built for boardroom elegance and long-lasting comfort.", "15499.00", 15, formal, frmImgs, 1);
        addCatalogEntry(catalog, "Cole Haan Wingtip Suede Brogue", "Cole Haan", "Detailed tan suede wingtip brogue oxford paired with lightweight cushioned formal sole.", "12999.00", 18, formal, frmImgs, 2);
        addCatalogEntry(catalog, "Johnston Bordeaux Leather Derby", "Johnston & Murphy", "Rich burgundy pebbled full-grain calfskin formal derby crafted for tailored occasions.", "13499.00", 16, formal, frmImgs, 3);
        addCatalogEntry(catalog, "Bass Weejuns Gloss Penny Loafer", "G.H. Bass", "Slip-on polished black leather penny loafer with hand-stitched moc toe and lugged formal sole.", "9999.00", 25, formal, frmImgs, 4);

        addCatalogEntry(catalog, "Birkenstock Arizona Birko-Flor", "Birkenstock", "Legendary two-strap slide sandal with anatomical cork-latex footbed and soft suede lining.", "4990.00", 50, sandals, sndImgs, 0);
        addCatalogEntry(catalog, "Birkenstock Taupe Suede Slide", "Birkenstock", "Contoured natural cork footbed slipper with velvety stone-taupe suede straps and metal buckles.", "6499.00", 42, sandals, sndImgs, 1);
        addCatalogEntry(catalog, "Havaianas Coastal Flip-Flop", "Havaianas", "Lightweight flexible Brazilian rubber beach flip-flop engineered for wet and dry grip.", "2199.00", 60, sandals, sndImgs, 2);
        addCatalogEntry(catalog, "Aldo Ivory Block-Heel Mule", "Aldo", "Minimalist open-toe ivory leather mule sandal with sculpted architectural heel.", "5799.00", 28, sandals, sndImgs, 3);

        addCatalogEntry(catalog, "Timberland 6-Inch Premium Boot", "Timberland", "Rugged waterproof nubuck leather combat boots built for outdoor durability and cold weather.", "13999.00", 30, boots, bootImgs, 0);
        addCatalogEntry(catalog, "Red Wing Heritage Iron Ranger", "Red Wing", "Iconic American work boot crafted from thick amber harness leather with Vibram 430 mini-lug sole.", "22500.00", 18, boots, bootImgs, 1);
        addCatalogEntry(catalog, "Thursday Captain Espresso Boot", "Thursday Boot Co.", "Handcrafted Goodyear-welted dark espresso full-grain leather cap-toe lace-up boot.", "16999.00", 20, boots, bootImgs, 2);
        addCatalogEntry(catalog, "Nike Lunar Force 1 Duckboot", "Nike", "All-weather olive water-repellent winter boot with studded traction outsole and Air cushioning.", "14995.00", 24, boots, bootImgs, 3);
        addCatalogEntry(catalog, "Blundstone Classic Ankle Boot", "Blundstone", "Supple tan pull-on leather ankle boot with stacked wooden heel and cushioned footbed.", "14499.00", 22, boots, bootImgs, 4);

        // +100 New Footwear Products (20 per category)
        String[][] extraSneakers = {
                {"Nike Dunk Low Panda", "Nike", "Clean two-tone leather court sneaker built for daily rotation.", "9695.00", "38"},
                {"Adidas Samba OG White", "Adidas", "Indoor football icon reimagined with soft leather and T-toe suede.", "8999.00", "32"},
                {"New Balance 550 Vintage", "New Balance", "Low-profile 1989 hoops oxford with perforated leather panels.", "9999.00", "26"},
                {"Converse Chuck 70 Hi Ivory", "Converse", "Heavyweight organic canvas sneaker with glossy foxing and OrthoLite comfort.", "5999.00", "44"},
                {"Nike Air Max 90 Terracotta", "Nike", "Visible Air cushioning paired with stitched leather and suede overlays.", "11495.00", "29"},
                {"Adidas Gazelle Indigo Suede", "Adidas", "Minimalist suede street sneaker with contrast serrated stripes.", "7999.00", "35"},
                {"Puma Palermo Leather Gum", "Puma", "Terrace archive sneaker grounded on a classic natural gum cupsole.", "6999.00", "40"},
                {"Reebok Club C 85 Chalk", "Reebok", "Soft garment leather court silhouette with lightweight EVA midsole.", "6499.00", "36"},
                {"Asics Japan S Platform", "Asics", "Basketball-inspired 1981 low-top upgraded with elevated cushioning.", "7499.00", "27"},
                {"Vans Authentic Classic Red", "Vans", "Original waffle-sole skate sneaker with sturdy double-stitched canvas.", "4499.00", "50"},
                {"Nike Blazer Mid '77 Vintage", "Nike", "Old-school b-ball mid-top with exposed foam tongue and suede toe.", "8495.00", "31"},
                {"Adidas Forum Low Shadow", "Adidas", "Strap-detailed street court shoe with plush leather collar.", "8599.00", "25"},
                {"New Balance 327 Olive Nylon", "New Balance", "70s wedge-heel runner silhouette wrapped with lugged trail outsole.", "8999.00", "34"},
                {"Nike Air Max 1 Anniversary", "Nike", "The pioneer visible Air lifestyle shoe finished in breathable mesh.", "12795.00", "22"},
                {"Veja Campo ChromeFree White", "Veja", "Sustainably tanned minimalist leather sneaker with wild Amazonian rubber sole.", "11999.00", "20"},
                {"Puma Suede Classic XXI", "Puma", "Full suede street icon featuring cushioned SoftFoam+ sockliner.", "6299.00", "45"},
                {"Reebok Classic Leather Legacy", "Reebok", "Die-cut EVA retro jogger sneaker built for effortless street comfort.", "6999.00", "30"},
                {"Onitsuka Tiger Mexico 66", "Onitsuka Tiger", "Heritage low-profile Japanese sneaker crafted in supple cowhide.", "10999.00", "19"},
                {"Converse Run Star Hike Canvas", "Converse", "Platform canvas sneaker anchored with jagged two-tone rubber tread.", "7999.00", "28"},
                {"Nike Killshot 2 Sail Gum", "Nike", "Low-profile racquetball classic combining textured suede and smooth leather.", "7995.00", "37"}
        };
        addBulkShoes(catalog, extraSneakers, sneakers, snkImgs, 6);

        String[][] extraRunning = {
                {"Nike Invincible 3 Carbon", "Nike", "Maximum ZoomX foam road cruiser built to absorb heavy mileage.", "16995.00", "24"},
                {"Adidas Adizero Boston 12", "Adidas", "Energyrods marathon trainer tuned for brisk tempo and race pace.", "13999.00", "28"},
                {"Asics Novablast 4 Cobalt", "Asics", "Trampoline-inspired outsole geometry delivering energetic daily bounce.", "11999.00", "30"},
                {"Brooks Ghost 16 Road", "Brooks", "Balanced nitrogen-infused DNA LOFT v3 cushioned neutral trainer.", "12499.00", "25"},
                {"Hoka Clifton 9 Midnight", "Hoka", "Featherlight stacked compression-molded EVA rocker running shoe.", "13999.00", "29"},
                {"Saucony Endorphin Speed 4", "Saucony", "Winged nylon-plate speed trainer engineered with PWRRUN PB foam.", "15499.00", "21"},
                {"New Balance Fresh Foam 1080v13", "New Balance", "Ultra-plush road runner with engineered hypoknit second-skin fit.", "14499.00", "27"},
                {"On Cloudmonster Slate", "On Running", "Oversized CloudTec pods paired with Speedboard snap for long runs.", "14999.00", "23"},
                {"Nike InfinityRN 4 Flyknit", "Nike", "Water-repellent Flyknit runner grounded by ReactX foam support.", "14295.00", "31"},
                {"Adidas Supernova Rise", "Adidas", "Dreamstrike+ super-foam road shoe designed for everyday comfort.", "11999.00", "34"},
                {"Asics Kayano 30 Stability", "Asics", "4D Guidance System stability runner engineered for overpronation control.", "15499.00", "22"},
                {"Hoka Bondi 8 Cloud White", "Hoka", "Ultra-cushioned pavement cruiser with extended heel crash pad.", "14999.00", "26"},
                {"Puma Velocity Nitro 3", "Puma", "Nitrogen-injected NITRO foam daily trainer with PUMAGRIP traction.", "9999.00", "33"},
                {"Nike Vomero 17 Metallic", "Nike", "Twin-foam ZoomX and Cushlon road shoe built for smooth high mileage.", "13995.00", "24"},
                {"Brooks Glycerin 21 Stealth", "Brooks", "Plush road runner featuring warp-knit upper and broad stable platform.", "13999.00", "20"},
                {"Saucony Triumph 21 Crimson", "Saucony", "High-stack daily runner offering responsive energy return on tarmac.", "13499.00", "25"},
                {"Mizuno Wave Rider 27", "Mizuno", "Enerzy wedge cushioning paired with signature propulsive Wave Plate.", "11499.00", "28"},
                {"New Balance FuelCell Rebel v4", "New Balance", "Light, agile PEBA-blend tempo shoe engineered for fast turnover.", "12499.00", "29"},
                {"Salomon Aero Glide Trail", "Salomon", "Reverse-camber cushioned road-to-trail shoe with Contagrip outsole.", "12999.00", "22"},
                {"Adidas Terrex Agravic Flow", "Adidas", "Continental rubber-lugged trail running shoe made for rocky terrain.", "11999.00", "26"}
        };
        addBulkShoes(catalog, extraRunning, running, runImgs, 0);

        String[][] extraFormal = {
                {"Church's Consul Black Calf", "Church's", "Goodyear-welted English straight-toe oxford in polished binder calfskin.", "21999.00", "12"},
                {"Loake 1880 Aldwych Mahogany", "Loake", "Hand-burnished Goodyear-welted mahogany calfskin dress oxford.", "18499.00", "15"},
                {"Clarks Whiddon Cap Black", "Clarks", "Breathable OrthoLite footbed formal derby built for all-day office wear.", "7999.00", "32"},
                {"Cole Haan GrandPro Wingtip", "Cole Haan", "Laser-perforated wingtip brogue paired with ultra-light Grand.OS sole.", "11499.00", "24"},
                {"Johnston & Murphy Melton", "Johnston & Murphy", "Classic sleek black cap-toe bal oxford tailored for formal suits.", "14999.00", "18"},
                {"Hugo Boss Carmel Monk Strap", "BOSS", "Double-buckle monk strap formal shoe crafted in smooth Italian leather.", "16499.00", "14"},
                {"Allen Edmonds McAllister Tan", "Allen Edmonds", "Medallion short-wing walnut dress brogue recraftable on leather sole.", "17999.00", "16"},
                {"G.H. Bass Larson Burgundy Weejun", "G.H. Bass", "Hand-sewn glossy burgundy penny loafer with padded leather heel sock.", "10499.00", "26"},
                {"Florsheim Midtown Plain Derby", "Florsheim", "Full-grain leather plain-toe formal blucher with moisture-wicking lining.", "8999.00", "28"},
                {"Ecco Helsinki 2 Apron Toe", "ECCO", "Scandinavian minimalist formal slip-on with shock-absorbing FLUIDFORM base.", "10999.00", "25"},
                {"Magnanni Marco Espresso Loafer", "Magnanni", "Hand-painted Bologna-flex Spanish calfskin formal apron loafer.", "19499.00", "13"},
                {"Geox Federico Black Formal", "Geox", "Patented perforated breathable sole formal lace-up oxford.", "9499.00", "27"},
                {"Bata Red Label Imperial Oxford", "Bata", "Crisp chestnut formal dress shoe with memory-cushioned insole.", "4999.00", "40"},
                {"Louis Philippe Crown Brogue", "Louis Philippe", "Hand-finished cognac wingtip formal shoe for ceremonial and executive wear.", "6499.00", "35"},
                {"Van Heusen Heritage Monk", "Van Heusen", "Single-strap formal dress monk shoe cut from soft burnished hide.", "5999.00", "33"},
                {"Aldo Brando Cognac Dress", "Aldo", "Modern almond-toe polished tan derby finished with stacked wooden heel.", "8499.00", "29"},
                {"Ruosh Artisan Wholecut Nero", "Ruosh", "Single-piece seamless black calfskin wholecut formal shoe.", "7999.00", "22"},
                {"Da Vinchi Milano Tassel Loafer", "Da Vinchi", "Braided calfskin tassel loafer crafted with cushioned goat-leather lining.", "9299.00", "20"},
                {"Meermin Elton Dark Brown Oxford", "Meermin", "Hand-welted French boxcalf formal oxford featuring closed-channel leather sole.", "15999.00", "15"},
                {"Grenson Archie Natural Welt", "Grenson", "Bold oversized-punched tan brogue formal shoe with contrast storm welt.", "18999.00", "14"}
        };
        addBulkShoes(catalog, extraFormal, formal, frmImgs, 0);

        String[][] extraSandals = {
                {"Birkenstock Boston Soft Footbed", "Birkenstock", "Classic closed-toe suede clog slipper featuring anatomical cork arch support.", "8990.00", "36"},
                {"Birkenstock Mayari Mocha Cross", "Birkenstock", "Crisscross toe-loop oiled-leather sandal shaped for natural foot alignment.", "5990.00", "38"},
                {"Adidas Adilette Comfort Slide", "Adidas", "Plush contoured Cloudfoam Plus pool slide for post-workout recovery.", "2799.00", "55"},
                {"Nike Victori One Shower Slide", "Nike", "One-piece soft foam slide with textured footbed and rolled strap.", "2495.00", "60"},
                {"Crocs Classic LiteRide Clog", "Crocs", "Featherweight breathable foam clog sandal with pivoting heel strap.", "4495.00", "48"},
                {"Teva Hurricane XLT2 Trail Sandal", "Teva", "Quick-dry webbing strap river sandal anchored by rugged Durabrasion lug sole.", "5499.00", "34"},
                {"Reef Cushion Phantom Flip-Flop", "Reef", "High-rebound contoured EVA beach sandal with anatomical arch support.", "2999.00", "52"},
                {"Havaianas Top Brazil Marine", "Havaianas", "Iconic slip-resistant textured footbed flip-flop built for hot summers.", "1999.00", "65"},
                {"Chaco Z/Cloud 2 Adventure", "Chaco", "Adjustable jacquard webbing outdoor sandal with LUVSEAT podiatrist footbed.", "7999.00", "25"},
                {"Puma Leadcat 2.0 Heritage Slide", "Puma", "Padded synthetic leather strap slide featuring molded IMEVA outsole.", "2299.00", "50"},
                {"Skechers Foamies Arch Fit Slide", "Skechers", "Podiatrist-certified arch-support sculpted foam recovery slide.", "3499.00", "44"},
                {"OOFOS OOahh Sport Recovery", "OOFOS", "Impact-absorbing OOfoam recovery slide engineered to reduce joint stress.", "4999.00", "30"},
                {"Woodland Outdoor Nubuck Sandal", "Woodland", "Heavy-duty triple-velcro olive leather outdoor sandal with gripped outsole.", "3995.00", "37"},
                {"Bata Comfit Cushion Fisherman", "Bata", "Closed-toe stitched comfort sandal with ventilated leather upper.", "2499.00", "45"},
                {"Clarks Breeze Sea Flip-Flop", "Clarks", "Ultra-soft EVA foam footbed casual thong sandal with subtle buckle accent.", "3799.00", "40"},
                {"Crocs Echo Clog Storm", "Crocs", "Sculpted streetwear foam clog featuring LiteRide drop-in footbed.", "5995.00", "32"},
                {"Aldo Minimal Cream Mule", "Aldo", "Squared-toe cushioned ivory slip-on dress sandal for effortless summer wear.", "4999.00", "28"},
                {"Metro Tan Ethnic Kolhapuri", "Metro", "Hand-braided vegetable-tanned leather slip-on sandal with cushioned heel.", "2699.00", "42"},
                {"Mochi Cushioned Double Buckle", "Mochi", "Adjustable twin-buckle casual slide sandal with lightweight cork base.", "2999.00", "39"},
                {"Keen Newport H2 Amphibious", "Keen", "Toe-protected washable cord-webbing sandal built for wet trails.", "8499.00", "24"}
        };
        addBulkShoes(catalog, extraSandals, sandals, sndImgs, 0);

        String[][] extraBoots = {
                {"Dr. Martens 1460 Smooth Black", "Dr. Martens", "8-eyelet Goodyear-welted combat boot with AirWair bouncing sole.", "14999.00", "28"},
                {"Timberland Heritage Chukka Wheat", "Timberland", "Mid-cut waterproof suede chukka boot with padded leather collar.", "11999.00", "31"},
                {"Blundstone #500 Stout Brown", "Blundstone", "Elastic-sided weatherproof pull-on Chelsea boot with XRD heel shock protection.", "14999.00", "25"},
                {"Red Wing Classic Moc 875", "Red Wing", "Iconic moccasin-toe Oro Legacy leather work boot on Traction Tred sole.", "23999.00", "16"},
                {"Thursday President Walnut Boot", "Thursday Boot Co.", "Clean plain-toe Goodyear-welted leather boot balanced for office or weekend.", "16499.00", "21"},
                {"Clarks Desert Boot Beeswax", "Clarks", "Iconic two-eyelet unlined leather chukka finished with natural crepe sole.", "10999.00", "30"},
                {"Salomon Quest 4 Gore-Tex", "Salomon", "High-cut waterproof backpacking hiking boot with ADV-C 4D stability chassis.", "17999.00", "19"},
                {"Merrell Moab 3 Mid Waterproof", "Merrell", "Trail-tested suede and mesh mid-cut hiking boot featuring Vibram TC5+ tread.", "11499.00", "29"},
                {"Columbia Newton Ridge Plus", "Columbia", "Lightweight Omni-Tech waterproof leather boot engineered for rocky climbs.", "9499.00", "34"},
                {"Wolverine 1000 Mile Heritage", "Wolverine", "Horween Chromexcel leather lace-up heritage boot crafted with stacked heel.", "24999.00", "14"},
                {"RM Williams Craftsman Chestnut", "R.M. Williams", "Wholecut yearling leather Australian Chelsea boot sculpted from single hide.", "28999.00", "11"},
                {"Sorel Caribou Winter Waterproof", "Sorel", "Seam-sealed nubuck cold-weather boot lined with removable ThermoPlus felt.", "14499.00", "22"},
                {"Woodland Camel Trail Ankle Boot", "Woodland", "Rugged oil-tanned camel nubuck ankle boot grounded on deep rubber cleats.", "5495.00", "40"},
                {"Danner Mountain Light Cascade", "Danner", "Full-grain leather stitchdown alpine hiking boot fitted with Vibram Kletterlift.", "25999.00", "13"},
                {"Ugg Classic Ultra Mini Chestnut", "UGG", "Plush twinface sheepskin ankle boot with lightweight Treadlite outsole.", "12999.00", "27"},
                {"Keen Targhee IV Mid Dry", "Keen", "Wide-toe waterproof trail boot built with KEEN.DRY breathable membrane.", "12499.00", "26"},
                {"Palladium Pampa Hi Canvas", "Palladium", "Military-inspired high-top canvas explorer boot with molded lugged toe cap.", "6999.00", "36"},
                {"Ecco Track 25 Gore-Tex", "ECCO", "Oiled nubuck outdoor lace-up boot delivering cushioned direct-injected sole.", "15499.00", "20"},
                {"Caterpillar Colorado 2.0", "CAT Footwear", "Goodyear-welted steel-shank leather work boot made for tough job sites.", "10999.00", "28"},
                {"Nike Manoa Leather Acorn", "Nike", "Trail-inspired cushioned leather boot combining street style with winter grip.", "8995.00", "32"}
        };
        addBulkShoes(catalog, extraBoots, boots, bootImgs, 0);

        Set<String> existingNames = productRepository.findAllNamesLowerCase();
        List<Product> toSave = new ArrayList<>();

        for (SeedShoe item : catalog) {
            if (existingNames.contains(item.name().toLowerCase())) {
                continue;
            }
            Product p = Product.builder()
                    .name(item.name())
                    .brand(item.brand())
                    .description(item.description())
                    .price(new BigDecimal(item.price()))
                    .stock(item.stock())
                    .category(item.category())
                    .isActive(true)
                    .build();
            p.setCreatedBy(defaultAdmin);

            List<ProductImage> imgs = new ArrayList<>();
            for (String url : item.images()) {
                imgs.add(ProductImage.builder().product(p).imageUrl(url).build());
            }
            p.setImages(imgs);
            toSave.add(p);
        }

        if (!toSave.isEmpty()) {
            productRepository.saveAll(toSave);
            log.info("Seeded {} additional shoe products (total catalog size: {}).", toSave.size(), productRepository.count());
        } else {
            log.info("All {} catalog shoe products already present.", productRepository.count());
        }
    }

    private void addBulkShoes(List<SeedShoe> catalog, String[][] rows, Category category,
                              List<String> pool, int imgStartIdx) {
        for (int i = 0; i < rows.length; i++) {
            String[] row = rows[i];
            addCatalogEntry(catalog, row[0], row[1], row[2], row[3], Integer.parseInt(row[4]), category, pool, imgStartIdx + i);
        }
    }

    private void addCatalogEntry(List<SeedShoe> catalog, String name, String brand, String desc,
                                 String price, int stock, Category category, List<String> pool, int idx) {
        String img1 = pool.get(Math.floorMod(idx, pool.size()));
        String img2 = pool.get(Math.floorMod(idx + 1, pool.size()));
        catalog.add(new SeedShoe(name, brand, desc, price, stock, category, List.of(img1, img2)));
    }

    private Category getOrCreateCategory(String name) {
        return categoryRepository.findByCategoryName(name)
                .orElseGet(() -> categoryRepository.save(Category.builder().categoryName(name).build()));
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
