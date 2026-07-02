package com.chat.uikit.setting;

import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.chat.base.base.WKBaseActivity;
import com.chat.base.utils.StringUtils;
import com.chat.uikit.R;
import com.chat.uikit.databinding.ActChangePasswordLayoutBinding;
import com.chat.uikit.user.service.UserModel;

/**
 * 修改密码页面
 */
public class ChangePasswordActivity extends WKBaseActivity<ActChangePasswordLayoutBinding> {

    private boolean isOldPasswordVisible = false;
    private boolean isNewPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected ActChangePasswordLayoutBinding getViewBinding() {
        return ActChangePasswordLayoutBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void setTitle(TextView titleTv) {
        titleTv.setText(R.string.change_password);
    }

    @Override
    protected void initView() {
        updatePasswordVisibility();
    }

    @Override
    protected void initListener() {
        // 旧密码显示/隐藏
        wkVBinding.ivOldPasswordVisibility.setOnClickListener(v -> {
            isOldPasswordVisible = !isOldPasswordVisible;
            updatePasswordVisibility();
        });

        // 新密码显示/隐藏
        wkVBinding.ivNewPasswordVisibility.setOnClickListener(v -> {
            isNewPasswordVisible = !isNewPasswordVisible;
            updatePasswordVisibility();
        });

        // 确认密码显示/隐藏
        wkVBinding.ivConfirmPasswordVisibility.setOnClickListener(v -> {
            isConfirmPasswordVisible = !isConfirmPasswordVisible;
            updatePasswordVisibility();
        });

        // 输入框内容变化监听
        wkVBinding.etOldPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                validateForm();
            }
        });

        wkVBinding.etNewPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                validateForm();
                checkNewPasswordMatch();
            }
        });

        wkVBinding.etConfirmPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                validateForm();
                checkPasswordMatch();
            }
        });

        // 确认修改按钮
        wkVBinding.btnConfirm.setOnClickListener(v -> submitPassword());
    }

    private void updatePasswordVisibility() {
        // 旧密码
        if (isOldPasswordVisible) {
            wkVBinding.etOldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
//            wkVBinding.ivOldPasswordVisibility.setImageResource(R.mipmap.ic_visibility);
        } else {
            wkVBinding.etOldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
//            wkVBinding.ivOldPasswordVisibility.setImageResource(R.mipmap.ic_visibility_off);
        }
        wkVBinding.etOldPassword.setSelection(wkVBinding.etOldPassword.getText().length());

        // 新密码
        if (isNewPasswordVisible) {
            wkVBinding.etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
//            wkVBinding.ivNewPasswordVisibility.setImageResource(R.mipmap.ic_visibility);
        } else {
            wkVBinding.etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
//            wkVBinding.ivNewPasswordVisibility.setImageResource(R.mipmap.ic_visibility_off);
        }
        wkVBinding.etNewPassword.setSelection(wkVBinding.etNewPassword.getText().length());

        // 确认密码
        if (isConfirmPasswordVisible) {
            wkVBinding.etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
//            wkVBinding.ivConfirmPasswordVisibility.setImageResource(R.mipmap.ic_visibility);
        } else {
            wkVBinding.etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
//            wkVBinding.ivConfirmPasswordVisibility.setImageResource(R.mipmap.ic_visibility_off);
        }
        wkVBinding.etConfirmPassword.setSelection(wkVBinding.etConfirmPassword.getText().length());
    }

    private void checkPasswordMatch() {
        String newPwd = wkVBinding.etNewPassword.getText().toString();
        String confirmPwd = wkVBinding.etConfirmPassword.getText().toString();

        if (!TextUtils.isEmpty(confirmPwd) && !TextUtils.isEmpty(newPwd)) {
            if (!newPwd.equals(confirmPwd)) {
                wkVBinding.tvPasswordTip.setText(R.string.password_not_match);
                wkVBinding.tvPasswordTip.setTextColor(ContextCompat.getColor(this, R.color.reminderColor));
                wkVBinding.tvPasswordTip.setVisibility(View.VISIBLE);
            } else {
                wkVBinding.tvPasswordTip.setVisibility(View.GONE);
            }
        } else {
            wkVBinding.tvPasswordTip.setVisibility(View.GONE);
        }
    }

    private void checkNewPasswordMatch() {
        String newPwd = wkVBinding.etNewPassword.getText().toString();
        String confirmPwd = wkVBinding.etConfirmPassword.getText().toString();

        if (!TextUtils.isEmpty(confirmPwd) && !TextUtils.isEmpty(newPwd)) {
            if (!newPwd.equals(confirmPwd)) {
                wkVBinding.tvPasswordTip.setText(R.string.password_not_match);
                wkVBinding.tvPasswordTip.setTextColor(ContextCompat.getColor(this, R.color.reminderColor));
                wkVBinding.tvPasswordTip.setVisibility(View.VISIBLE);
            } else {
                wkVBinding.tvPasswordTip.setVisibility(View.GONE);
            }
        } else {
            wkVBinding.tvPasswordTip.setVisibility(View.GONE);
        }
    }

    private void validateForm() {
        String oldPwd = wkVBinding.etOldPassword.getText().toString();
        String newPwd = wkVBinding.etNewPassword.getText().toString();
        String confirmPwd = wkVBinding.etConfirmPassword.getText().toString();

        boolean isValid = !TextUtils.isEmpty(oldPwd)
                && !TextUtils.isEmpty(newPwd)
                && !TextUtils.isEmpty(confirmPwd)
                && newPwd.equals(confirmPwd)
                && newPwd.length() >= 6;

        wkVBinding.btnConfirm.setEnabled(isValid);
        wkVBinding.btnConfirm.setAlpha(isValid ? 1.0f : 0.5f);
    }

    private void submitPassword() {
        String oldPwd = wkVBinding.etOldPassword.getText().toString().trim();
        String newPwd = wkVBinding.etNewPassword.getText().toString().trim();
        String confirmPwd = wkVBinding.etConfirmPassword.getText().toString().trim();

        // 验证旧密码
        if (TextUtils.isEmpty(oldPwd)) {
            showToast(R.string.please_input_old_password);
            return;
        }

        // 验证新密码
        if (TextUtils.isEmpty(newPwd)) {
            showToast(R.string.please_input_new_password);
            return;
        }

        if (newPwd.length() < 6) {
            showToast(R.string.password_too_short);
            return;
        }

        // 验证确认密码
        if (TextUtils.isEmpty(confirmPwd)) {
            showToast(R.string.please_input_confirm_password);
            return;
        }

        // 验证两次密码是否一致
        if (!newPwd.equals(confirmPwd)) {
            showToast(R.string.password_not_match);
            return;
        }

        // 显示加载中
        loadingPopup.show();

        // 调用修改密码接口
        UserModel.getInstance().changePassword(oldPwd, newPwd, confirmPwd, (code, msg) -> {
            runOnUiThread(() -> {
                if (loadingPopup != null && loadingPopup.isShow()) {
                    loadingPopup.dismiss();
                }
                System.out.println("=========================code====="+code);
                if (code == 200) {
                    showToast(R.string.change_password_success);
                    finish();
                }else{
                    showToast(TextUtils.isEmpty(msg) ? getString(R.string.change_password_failed) : msg);
                }
            });
        });
    }

    /**
     * 简单的TextWatcher实现
     */
    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
