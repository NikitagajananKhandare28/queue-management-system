package com.restaurant.foodorder;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import de.hdodenhof.circleimageview.CircleImageView;
import java.util.*;
import android.content.ActivityNotFoundException;
import android.speech.RecognizerIntent;
import java.util.Locale;


public class HomeFragment extends Fragment {

    // ── Views ────────────────────────────────────────────────
    private TextView tvGreeting, tvQueueAhead, tvWaitTime, tvMenuCount;
    private EditText etSearch;
    private CircleImageView ivProfileAvatar;
    private LinearLayout layoutCategories;
    private LinearLayout layoutSearchResults, layoutNoResults, layoutSuggestions;
    private RecyclerView rvPopularItems, rvMenuItems, rvSearchResults;
    private ProgressBar progressBar;
    private LinearLayout layoutCartSnackbar;
    private TextView tvSnackbarMsg, tvViewCart;

    // ── State ────────────────────────────────────────────────
    private List<FoodItem> allMenuItems = new ArrayList<>();
    private List<FoodItem> popularItems = new ArrayList<>();
    private List<String> categories = new ArrayList<>();
    private String selectedCategory = "All";

    // ── Adapters ─────────────────────────────────────────────
    private FoodCardAdapter menuAdapter;
    private FoodCardAdapter popularAdapter;
    private SearchResultAdapter searchAdapter;

    // ── Firestore ────────────────────────────────────────────
    private ListenerRegistration menuListener;
    private ListenerRegistration queueListener;
    private ListenerRegistration userListener;

    // ── Handlers ─────────────────────────────────────────────
    private final Handler snackbarHandler = new Handler();
    private static final int VOICE_REQUEST_CODE = 1001;

    // ── Current user's active order ID (for queue position) ──
    private String currentUserOrderId = null;
    private long minutesPerOrder = 20; // default, loaded from appConfig

    // ════════════════════════════════════════════════════════

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupAdapters();
        setupSearch();
        setupClickListeners();
        loadUserProfile();
        loadAvgPrepTime();       // ✅ load admin's avg time first
        startMenuListener();
        startQueueListener();    // ✅ fixed queue listener
    }

    // ══════════════════════════════════════════════════
    //  BIND VIEWS
    // ══════════════════════════════════════════════════
    private void bindViews(View v) {
        tvGreeting        = v.findViewById(R.id.tvGreeting);
        tvQueueAhead      = v.findViewById(R.id.tvQueueAhead);
        tvWaitTime        = v.findViewById(R.id.tvWaitTime);
        tvMenuCount       = v.findViewById(R.id.tvMenuCount);
        etSearch          = v.findViewById(R.id.etSearch);
        ivProfileAvatar   = v.findViewById(R.id.ivProfileAvatar);
        layoutCategories  = v.findViewById(R.id.layoutCategories);
        layoutSearchResults = v.findViewById(R.id.layoutSearchResults);
        layoutNoResults   = v.findViewById(R.id.layoutNoResults);
        layoutSuggestions = v.findViewById(R.id.layoutSuggestions);
        rvPopularItems    = v.findViewById(R.id.rvPopularItems);
        rvMenuItems       = v.findViewById(R.id.rvMenuItems);
        rvSearchResults   = v.findViewById(R.id.rvSearchResults);
        progressBar       = v.findViewById(R.id.homeProgressBar);
        layoutCartSnackbar = v.findViewById(R.id.layoutCartSnackbar);
        tvSnackbarMsg     = v.findViewById(R.id.tvSnackbarMsg);
        tvViewCart        = v.findViewById(R.id.tvViewCart);
    }

    // ══════════════════════════════════════════════════
    //  ADAPTERS
    // ══════════════════════════════════════════════════
    private void setupAdapters() {
        rvPopularItems.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvMenuItems.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvSearchResults.setLayoutManager(new LinearLayoutManager(getContext()));

        popularAdapter = new FoodCardAdapter(
                getContext(), new ArrayList<>(),
                item -> onAddToCart(item),
                item -> onItemClicked(item));

        menuAdapter = new FoodCardAdapter(
                getContext(), new ArrayList<>(),
                item -> onAddToCart(item),
                item -> onItemClicked(item));

        searchAdapter = new SearchResultAdapter(
                getContext(), new ArrayList<>(),
                item -> onSearchItemTapped(item));

        rvPopularItems.setAdapter(popularAdapter);
        rvMenuItems.setAdapter(menuAdapter);
        rvSearchResults.setAdapter(searchAdapter);
    }

    // ══════════════════════════════════════════════════
    //  CLICK LISTENERS
    // ══════════════════════════════════════════════════
    private void setupClickListeners() {
        ivProfileAvatar.setOnClickListener(v ->
                startActivity(new Intent(getContext(), ProfileActivity.class)));

        requireView().findViewById(R.id.tvPopularSeeAll).setOnClickListener(v -> {
            selectedCategory = "All";
            buildCategoryChips();
            filterAndShowMenu("All");
        });

        requireView().findViewById(R.id.tvCategorySeeAll).setOnClickListener(v -> {
            selectedCategory = "All";
            buildCategoryChips();
            filterAndShowMenu("All");
        });

        tvViewCart.setOnClickListener(v ->
                startActivity(new Intent(getContext(), CartActivity.class)));

        requireView().findViewById(R.id.ivFilter).setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a food name...");
            try {
                startActivityForResult(intent, VOICE_REQUEST_CODE);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(getContext(), "Voice search not supported",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ══════════════════════════════════════════════════
    //  LOAD AVG PREP TIME FROM ADMIN CONFIG
    // ══════════════════════════════════════════════════
    private void loadAvgPrepTime() {
        FirebaseFirestore.getInstance()
                .collection("appConfig").document("queue")
                .addSnapshotListener((snap, e) -> {
                    if (!isAdded() || e != null || snap == null) return;
                    Long avg = snap.getLong("avgPrepTimeMins");
                    if (avg != null) minutesPerOrder = avg;
                });
    }

    // ══════════════════════════════════════════════════
    //  USER PROFILE LISTENER
    // ══════════════════════════════════════════════════
    private void loadUserProfile() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        userListener = FirebaseFirestore.getInstance()
                .collection("users").document(uid)
                .addSnapshotListener((snap, e) -> {
                    if (!isAdded() || e != null || snap == null || !snap.exists()) return;

                    String name = snap.getString("name");
                    if (name == null || name.isEmpty()) name = "User";
                    tvGreeting.setText("Hello, " + name + " 👋");

                    String photoUrl = snap.getString("photoUrl");
                    if (photoUrl != null && !photoUrl.isEmpty()) {
                        Glide.with(this)
                                .load(photoUrl)
                                .placeholder(R.drawable.ic_default_avatar)
                                .circleCrop()
                                .transition(DrawableTransitionOptions.withCrossFade())
                                .into(ivProfileAvatar);
                    }
                });
    }

    // ══════════════════════════════════════════════════
    //  MENU LISTENER
    // ══════════════════════════════════════════════════
    private void startMenuListener() {
        progressBar.setVisibility(View.VISIBLE);

        menuListener = FirebaseFirestore.getInstance()
                .collection("foodItems")
                .addSnapshotListener((snap, e) -> {
                    if (!isAdded()) return;
                    progressBar.setVisibility(View.GONE);
                    if (e != null || snap == null) return;

                    allMenuItems.clear();
                    popularItems.clear();
                    Set<String> catSet = new LinkedHashSet<>();
                    catSet.add("All");

                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        FoodItem item = doc.toObject(FoodItem.class);
                        if (item == null) continue;
                        item.setItemId(doc.getId());
                        allMenuItems.add(item);
                        if (item.isBestseller()) popularItems.add(item);
                        if (item.getCategory() != null && !item.getCategory().isEmpty())
                            catSet.add(item.getCategory());
                    }

                    categories.clear();
                    categories.addAll(catSet);

                    buildCategoryChips();
                    popularAdapter.updateData(new ArrayList<>(popularItems));
                    filterAndShowMenu(selectedCategory);
                    tvMenuCount.setText(allMenuItems.size() + " items");
                });
    }

    // ══════════════════════════════════════════════════
    //  ✅ FIXED QUEUE LISTENER
    //  Reads from "orders" collection (not "queue")
    //  Shows: how many PENDING orders are ahead of user
    //  Updates live when admin changes any order status
    // ══════════════════════════════════════════════════
    private void startQueueListener() {
        String uid = FirebaseAuth.getInstance().getUid();

        queueListener = FirebaseFirestore.getInstance()
                .collection("orders")
                .whereEqualTo("status", "PENDING")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (!isAdded()) return;
                    if (error != null) {
                        android.util.Log.e("Queue", "Queue error: " + error.getMessage());
                        return;
                    }
                    if (snapshots == null) return;

                    int totalPending = snapshots.size();
                    int ordersAhead = 0;
                    boolean userHasPendingOrder = false;

                    // Count how many orders are BEFORE the current user's order
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String orderUserId = doc.getString("userId");

                        if (uid != null && uid.equals(orderUserId)) {
                            // Found current user's order — stop counting
                            userHasPendingOrder = true;
                            currentUserOrderId = doc.getId();
                            break;
                        }
                        ordersAhead++;
                    }

                    final int ahead = ordersAhead;
                    final boolean hasPending = userHasPendingOrder;
                    final int total = totalPending;

                    requireActivity().runOnUiThread(() -> {
                        if (!hasPending) {
                            // User has no pending order — show total queue count
                            tvQueueAhead.setText(total + " order"
                                    + (total == 1 ? "" : "s") + " in queue");
                            tvWaitTime.setText("~" + (total * minutesPerOrder) + " min");
                        } else if (ahead == 0) {
                            // User is next!
                            tvQueueAhead.setText("🎉 You're next!");
                            tvWaitTime.setText("~0 min");
                        } else {
                            // User has orders ahead of them
                            tvQueueAhead.setText(ahead + " order"
                                    + (ahead == 1 ? "" : "s") + " ahead");
                            tvWaitTime.setText("~" + (ahead * minutesPerOrder) + " min");
                        }
                    });
                });
    }

    // ══════════════════════════════════════════════════
    //  CATEGORY CHIPS
    // ══════════════════════════════════════════════════
    private void buildCategoryChips() {
        if (!isAdded()) return;
        layoutCategories.removeAllViews();

        for (String cat : categories) {
            boolean active = cat.equals(selectedCategory);
            TextView chip = new TextView(getContext());

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setText(getEmoji(cat) + "  " + cat);
            chip.setTextSize(13f);
            chip.setPadding(dp(18), dp(10), dp(18), dp(10));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);

            if (active) {
                chip.setBackgroundResource(R.drawable.bg_category_active);
                chip.setTextColor(android.graphics.Color.WHITE);
            } else {
                chip.setBackgroundResource(R.drawable.bg_category_inactive);
                chip.setTextColor(android.graphics.Color.parseColor("#333333"));
            }

            final String finalCat = cat;
            chip.setOnClickListener(v -> {
                selectedCategory = finalCat;
                buildCategoryChips();
                filterAndShowMenu(finalCat);
            });

            layoutCategories.addView(chip);
        }
    }

    private String getEmoji(String cat) {
        if (cat == null) return "🍽️";
        switch (cat.toLowerCase().trim()) {
            case "all":         return "🍽️";
            case "snacks":      return "🍿";
            case "beverages":
            case "drinks":      return "☕";
            case "starters":    return "🥗";
            case "main course":
            case "main":        return "🍛";
            case "desserts":    return "🍰";
            case "breads":      return "🍞";
            case "pizza":       return "🍕";
            case "burgers":     return "🍔";
            case "chinese":     return "🍜";
            case "biryani":     return "🍚";
            default:            return "🍽️";
        }
    }

    // ══════════════════════════════════════════════════
    //  MENU FILTERING
    // ══════════════════════════════════════════════════
    private void filterAndShowMenu(String category) {
        List<FoodItem> filtered = new ArrayList<>();
        for (FoodItem item : allMenuItems) {
            if ("All".equals(category) || category.equals(item.getCategory()))
                filtered.add(item);
        }
        menuAdapter.updateData(filtered);
        tvMenuCount.setText(filtered.size() + " items");
    }

    // ══════════════════════════════════════════════════
    //  SEARCH
    // ══════════════════════════════════════════════════
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    hideSearchPanel();
                    layoutSuggestions.setVisibility(View.GONE);
                } else {
                    showLiveSuggestions(query);
                    doSearch(query);
                }
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                doSearch(etSearch.getText().toString().trim());
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    private void showLiveSuggestions(String query) {
        layoutSuggestions.removeAllViews();
        String q = query.toLowerCase().trim();
        List<FoodItem> matched = new ArrayList<>();

        for (FoodItem item : allMenuItems) {
            if (item.getName() != null && item.getName().toLowerCase().contains(q))
                matched.add(item);
            if (matched.size() >= 5) break;
        }

        if (matched.isEmpty()) {
            layoutSuggestions.setVisibility(View.GONE);
            return;
        }

        layoutSuggestions.setVisibility(View.VISIBLE);
        for (FoodItem s : matched) {
            TextView chip = new TextView(getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setText("🔍  " + s.getName());
            chip.setTextSize(13f);
            chip.setTextColor(android.graphics.Color.parseColor("#333333"));
            chip.setPadding(dp(12), dp(10), dp(12), dp(10));
            chip.setBackgroundResource(R.drawable.bg_suggestion_chip);
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> {
                etSearch.setText(s.getName());
                etSearch.setSelection(s.getName().length());
                layoutSuggestions.setVisibility(View.GONE);
                doSearch(s.getName());
                hideKeyboard();
            });
            layoutSuggestions.addView(chip);
        }
    }

    private void doSearch(String query) {
        List<FoodItem> results = new ArrayList<>();
        String q = query.toLowerCase().trim();

        for (FoodItem item : allMenuItems) {
            boolean n = item.getName() != null && item.getName().toLowerCase().contains(q);
            boolean c = item.getCategory() != null && item.getCategory().toLowerCase().contains(q);
            boolean d = item.getDescription() != null && item.getDescription().toLowerCase().contains(q);
            if (n || c || d) results.add(item);
        }

        showSearchPanel();

        if (!results.isEmpty()) {
            searchAdapter.updateData(results);
            rvSearchResults.setVisibility(View.VISIBLE);
            layoutNoResults.setVisibility(View.GONE);
            TextView label = requireView().findViewById(R.id.tvSearchLabel);
            label.setText(results.size() + " result"
                    + (results.size() == 1 ? "" : "s") + " for \"" + query + "\"");
        } else {
            rvSearchResults.setVisibility(View.GONE);
            layoutNoResults.setVisibility(View.VISIBLE);
            buildSuggestions();
        }
    }

    private void buildSuggestions() {
        layoutSuggestions.removeAllViews();
        List<FoodItem> avail = new ArrayList<>();
        for (FoodItem item : allMenuItems) if (item.isAvailable()) avail.add(item);
        Collections.shuffle(avail);
        int max = Math.min(4, avail.size());
        for (int i = 0; i < max; i++) {
            FoodItem s = avail.get(i);
            TextView chip = new TextView(getContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(8);
            chip.setLayoutParams(lp);
            chip.setText(s.getName());
            chip.setTextSize(12f);
            chip.setTextColor(android.graphics.Color.parseColor("#FF6B00"));
            chip.setPadding(dp(12), dp(7), dp(12), dp(7));
            chip.setBackgroundResource(R.drawable.bg_suggestion_chip);
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> {
                etSearch.setText(s.getName());
                etSearch.setSelection(s.getName().length());
            });
            layoutSuggestions.addView(chip);
        }
    }

    private void showSearchPanel() { layoutSearchResults.setVisibility(View.VISIBLE); }

    private void hideSearchPanel() {
        layoutSearchResults.setVisibility(View.GONE);
        layoutNoResults.setVisibility(View.GONE);
        rvSearchResults.setVisibility(View.GONE);
    }

    private void onSearchItemTapped(FoodItem item) {
        if (item == null || item.getItemId() == null) return;
        hideKeyboard();
        etSearch.clearFocus();
        hideSearchPanel();
        layoutSuggestions.setVisibility(View.GONE);
        Intent intent = new Intent(getContext(), ItemDetailActivity.class);
        intent.putExtra("itemId", item.getItemId());
        startActivity(intent);
    }

    // ══════════════════════════════════════════════════
    //  CART
    // ══════════════════════════════════════════════════
    private void onAddToCart(FoodItem item) {
        if (item == null) return;
        if (!item.isAvailable()) {
            Toast.makeText(getContext(),
                    item.getName() + " is currently not available 😕",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        CartManager.getInstance().addItem(item);
        showCartSnackbar(item.getName());
    }

    private void onItemClicked(FoodItem item) {
        if (item == null || item.getItemId() == null) return;
        Intent intent = new Intent(getContext(), ItemDetailActivity.class);
        intent.putExtra("itemId", item.getItemId());
        startActivity(intent);
    }

    public void showCartSnackbar(String itemName) {
        tvSnackbarMsg.setText(itemName + " added to cart!");
        layoutCartSnackbar.setVisibility(View.VISIBLE);
        layoutCartSnackbar.setAlpha(0f);
        layoutCartSnackbar.animate().alpha(1f).setDuration(200).start();

        snackbarHandler.removeCallbacksAndMessages(null);
        snackbarHandler.postDelayed(() -> {
            layoutCartSnackbar.animate()
                    .alpha(0f).setDuration(200)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            layoutCartSnackbar.setVisibility(View.GONE);
                            layoutCartSnackbar.setAlpha(1f);
                        }
                    }).start();
        }, 5500);
    }

    // ══════════════════════════════════════════════════
    //  UTILS
    // ══════════════════════════════════════════════════
    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private void hideKeyboard() {
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager)
                        requireActivity().getSystemService(
                                android.content.Context.INPUT_METHOD_SERVICE);
        View focused = requireActivity().getCurrentFocus();
        if (focused != null) imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST_CODE
                && resultCode == android.app.Activity.RESULT_OK
                && data != null) {
            ArrayList<String> results =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String spoken = results.get(0);
                etSearch.setText(spoken);
                etSearch.setSelection(spoken.length());
                doSearch(spoken);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        snackbarHandler.removeCallbacksAndMessages(null);
        if (menuListener  != null) menuListener.remove();
        if (queueListener != null) queueListener.remove();
        if (userListener  != null) userListener.remove();
    }
}