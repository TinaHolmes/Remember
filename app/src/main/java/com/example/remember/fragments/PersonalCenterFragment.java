package com.example.remember.fragments;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.remember.LoginActivity;
import com.example.remember.R;
import com.example.remember.models.User;
import com.example.remember.utils.SessionManager;

import java.io.ByteArrayOutputStream;

import cn.bmob.v3.BmobUser;
import cn.bmob.v3.exception.BmobException;
import cn.bmob.v3.listener.UpdateListener;

public class PersonalCenterFragment extends Fragment {

    private static final int MAX_AVATAR_SIZE = 200;

    private ImageView ivAvatar;
    private TextView tvUsername;
    private Button btnLogout;
    private SessionManager sessionManager;

    private LinearLayout layoutChangePwd, layoutChangeNickname;
    private LinearLayout layoutAbout;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    syncAvatarToCloud(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_personal_center, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = SessionManager.getInstance(requireContext());

        initViews(view);
        setupClickListeners();
        loadUserInfo();
    }

    private void initViews(View view) {
        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUsername = view.findViewById(R.id.tv_username);
        btnLogout = view.findViewById(R.id.btn_logout);

        layoutChangePwd = view.findViewById(R.id.layout_change_pwd);
        layoutChangeNickname = view.findViewById(R.id.layout_change_nickname);
        layoutAbout = view.findViewById(R.id.layout_about);

        ImageView ivEditAvatar = view.findViewById(R.id.iv_edit_avatar);
        ivEditAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
            }
        });
    }

    private void setupClickListeners() {
        // 头像点击
        ivAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
            }
        });

        // 修改密码
        layoutChangePwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUpdatePasswordDialog();
            }
        });

        // 修改昵称
        layoutChangeNickname.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUpdateUsernameDialog();
            }
        });

        // 关于我们
        layoutAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAboutDialog();
            }
        });

        // 退出登录
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutConfirmDialog();
            }
        });
    }

    private void loadUserInfo() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser != null) {
            String username = currentUser.getUsername();
            if (username != null) {
                tvUsername.setText(username);
                sessionManager.updateUsername(username);
            }
            loadAvatar();
        } else {
            String username = sessionManager.getUsername();
            if (username != null) {
                tvUsername.setText(username);
            }
            loadAvatar();
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.about)
                .setMessage(getString(R.string.about_message))
                .setPositiveButton(R.string.confirm, null)
                .show();
    }

    private void syncAvatarToCloud(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(requireContext().getContentResolver(), uri);
            bitmap = scaleBitmap(bitmap, MAX_AVATAR_SIZE, MAX_AVATAR_SIZE);

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
            byte[] bytes = byteArrayOutputStream.toByteArray();
            String base64Data = Base64.encodeToString(bytes, Base64.DEFAULT);

            User currentUser = BmobUser.getCurrentUser(User.class);
            if (currentUser == null) {
                Toast.makeText(getContext(), R.string.please_login, Toast.LENGTH_SHORT).show();
                return;
            }

            User newUser = new User();
            newUser.setAvatarData(base64Data);

            final Bitmap finalBitmap = bitmap;
            newUser.update(currentUser.getObjectId(), new UpdateListener() {
                @Override
                public void done(BmobException e) {
                    if (e == null) {
                        ivAvatar.setImageBitmap(finalBitmap);
                        Toast.makeText(getContext(), R.string.avatar_updated, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), getString(R.string.avatar_update_failed) + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (Exception e) {
            Toast.makeText(getContext(), R.string.process_image_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadAvatar() {
        User currentUser = BmobUser.getCurrentUser(User.class);
        if (currentUser != null && currentUser.getAvatarData() != null) {
            try {
                byte[] bytes = Base64.decode(currentUser.getAvatarData(), Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                ivAvatar.setImageBitmap(bitmap);
            } catch (Exception e) {
                createDefaultAvatarForUser();
            }
        } else {
            createDefaultAvatarForUser();
        }
    }

    private void createDefaultAvatarForUser() {
        String username = tvUsername.getText().toString();
        char firstLetter = username != null && !username.isEmpty() ? username.charAt(0) : 'U';
        ivAvatar.setImageBitmap(createDefaultAvatar(firstLetter));
    }

    private void showUpdateUsernameDialog() {
        EditText input = new EditText(getContext());
        User currentUser = BmobUser.getCurrentUser(User.class);
        input.setText(currentUser != null ? currentUser.getUsername() : sessionManager.getUsername());

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.change_nickname)
                .setView(input)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (newName.isEmpty()) {
                        Toast.makeText(getContext(), R.string.nickname_cannot_empty, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    User newUser = new User();
                    newUser.setUsername(newName);
                    User currentUser2 = BmobUser.getCurrentUser(User.class);
                    if (currentUser2 == null) {
                        Toast.makeText(getContext(), R.string.please_login, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    newUser.update(currentUser2.getObjectId(), new UpdateListener() {
                        @Override
                        public void done(BmobException e) {
                            if (e == null) {
                                sessionManager.updateUsername(newName);
                                tvUsername.setText(newName);
                                Toast.makeText(getContext(), R.string.update_success, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), getString(R.string.update_failed) + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showUpdatePasswordDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_change_pwd, null);
        EditText etOld = dialogView.findViewById(R.id.et_old_pwd);
        EditText etNew = dialogView.findViewById(R.id.et_new_pwd);
        EditText etConfirm = dialogView.findViewById(R.id.et_confirm_pwd);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.change_password)
                .setView(dialogView)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    String oldPwd = etOld.getText().toString().trim();
                    String newPwd = etNew.getText().toString().trim();
                    String confirmPwd = etConfirm.getText().toString().trim();

                    if (oldPwd.isEmpty()) {
                        Toast.makeText(getContext(), R.string.enter_old_password, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPwd.length() < 6) {
                        Toast.makeText(getContext(), R.string.password_length, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPwd.equals(confirmPwd)) {
                        Toast.makeText(getContext(), R.string.password_not_match, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    BmobUser.updateCurrentUserPassword(oldPwd, newPwd, new UpdateListener() {
                        @Override
                        public void done(BmobException e) {
                            if (e == null) {
                                Toast.makeText(getContext(), R.string.password_updated, Toast.LENGTH_SHORT).show();
                                etOld.setText("");
                                etNew.setText("");
                                etConfirm.setText("");
                            } else {
                                if (e.getErrorCode() == 9015) {
                                    Toast.makeText(getContext(), R.string.old_password_error, Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(getContext(), getString(R.string.update_failed) + e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showLogoutConfirmDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    BmobUser.logOut();
                    sessionManager.logoutUser();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private Bitmap createDefaultAvatar(char letter) {
        int width = 200, height = 200;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFF6B6B);
        canvas.drawCircle(width / 2f, height / 2f, width / 2f, paint);
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(100);
        paint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = paint.getFontMetrics();
        canvas.drawText(String.valueOf(letter), width / 2f, height / 2f - (fm.ascent + fm.descent) / 2f, paint);
        return bitmap;
    }

    private Bitmap scaleBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        float ratio = Math.min((float) maxWidth / bitmap.getWidth(), (float) maxHeight / bitmap.getHeight());
        return Bitmap.createScaledBitmap(bitmap, Math.round(bitmap.getWidth() * ratio), Math.round(bitmap.getHeight() * ratio), true);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserInfo();
    }
}