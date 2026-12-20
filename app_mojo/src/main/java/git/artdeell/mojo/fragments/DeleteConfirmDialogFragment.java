package git.artdeell.mojo.fragments;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import java.io.IOException;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;

public class DeleteConfirmDialogFragment extends DialogFragment {
    private final Instance mInstance = Instances.loadSelectedInstance();
    private Runnable mOnDeletedListener;

    public void setOnDeletedListener(@Nullable Runnable listener) {
        mOnDeletedListener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        if (mInstance == null) dismiss();
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_delete_confirm, null, false);
        Button cancelButton = view.findViewById(R.id.delete_dialog_cancel);
        Button confirmButton = view.findViewById(R.id.delete_dialog_confirm);

        cancelButton.setOnClickListener(v -> dismiss());
        confirmButton.setOnClickListener(v -> {
            if (mInstance == null) {
                dismiss();
                return;
            }
            InstanceIconProvider.dropIcon(mInstance);
            dismiss();
            try {
                Instances.removeInstance(mInstance);
            } catch (IOException e) {
                Tools.showErrorRemote(e);
            }
            if (mOnDeletedListener != null) {
                mOnDeletedListener.run();
            } else {
                Tools.removeCurrentFragment(requireActivity());
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    public static String TAG = "delete_dialog_confirm";
}
